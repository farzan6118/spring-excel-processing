package com.github.farzan6118.service.impl;

import com.github.farzan6118.controller.UploadResult;
import com.github.farzan6118.entity.PersonRecord;
import com.github.farzan6118.entity.dto.request.PersonRecordExportFilter;
import com.github.farzan6118.entity.dto.response.UserReportResponseDto;
import com.github.farzan6118.repository.PersonRecordRepository;
import com.github.farzan6118.service.ExcelService;
import com.github.farzan6118.service.excel.ExcelDownload;
import com.github.farzan6118.service.excel.ExcelSheets;
import com.github.farzan6118.service.excel.ExcelWorkbook;
import com.github.farzan6118.service.excel.PersianExcelWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExcelServiceImpl implements ExcelService {
    private static final List<String> HEADERS = List.of("firstname", "lastname", "gender", "country", "age", "date", "id", "uuid", "checkone", "checktwo");
    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
            DateTimeFormatter.ofPattern("d/M/uuuu", Locale.ROOT),
            DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT),
            DateTimeFormatter.ofPattern("M/d/uuuu", Locale.ROOT),
            DateTimeFormatter.ofPattern("MM/dd/uuuu", Locale.ROOT),
            DateTimeFormatter.ofPattern("d-M-uuuu", Locale.ROOT),
            DateTimeFormatter.ofPattern("dd-MM-uuuu", Locale.ROOT));

    private final PersonRecordRepository repository;
    private final ExcelSheets excelSheets;
    private final ExcelDownload excelDownload;
    private final MessageSource messageSource;

    @Override
    @Transactional
    public ResponseEntity<UploadResult> uploadExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Excel file is empty");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !(filename.toLowerCase(Locale.ROOT).endsWith(".xls") || filename.toLowerCase(Locale.ROOT).endsWith(".xlsx"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only .xls and .xlsx files are supported");
        }

        int inserted = 0;
        int updated = 0;
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workbook has no sheets");
            }
            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(sheet.getFirstRowNum());
            if (header == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workbook has no header row");
            }
            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            java.util.Map<String, Integer> columns = readColumns(header, formatter);

            for (int index = header.getRowNum() + 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (row == null || isBlank(row, columns, formatter)) continue;
                int rowNumber = index + 1;
                try {
                    String sourceId = value(row, columns, "id", formatter);
                    UUID uuid = UUID.fromString(value(row, columns, "uuid", formatter));
                    Optional<PersonRecord> existing = repository.findBySourceId(sourceId);
                    PersonRecord record = existing.orElseGet(PersonRecord::new);
                    record.setUuid(uuid);
                    record.setFirstName(value(row, columns, "firstname", formatter));
                    record.setLastName(value(row, columns, "lastname", formatter));
                    record.setGender(value(row, columns, "gender", formatter));
                    record.setCountry(value(row, columns, "country", formatter));
                    record.setAge(Integer.valueOf(value(row, columns, "age", formatter)));
                    record.setDate(readDate(row.getCell(columns.get("date")), formatter));
                    record.setSourceId(sourceId);
                    record.setCheckOne(readDate(row.getCell(columns.get("checkone")), formatter));
                    record.setCheckTwo(readDate(row.getCell(columns.get("checktwo")), formatter));
                    repository.save(record);
                    if (existing.isPresent()) updated++; else inserted++;
                } catch (RuntimeException ex) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid data in row " + rowNumber + ": " + ex.getMessage(), ex);
                }
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read Excel workbook", ex);
        }
        return ResponseEntity.ok(new UploadResult(inserted, updated));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<StreamingResponseBody> exportExcel(PersonRecordExportFilter filter) {
        List<UserReportResponseDto> rows = repository.findForExport(filter).stream()
                .map(record -> new UserReportResponseDto(record.getFirstName(), record.getLastName(),
                        record.getGender(), record.getCountry(), record.getAge(), record.getDate(),
                        record.getSourceId(), record.getUuid(), record.getCheckOne(), record.getCheckTwo()))
                .toList();
        var sheet = excelSheets.sampleOne();
        var locale = LocaleContextHolder.getLocale();
        StreamingResponseBody body = outputStream -> {
            try (PersianExcelWriter writer = new PersianExcelWriter(messageSource, locale)) {
                writer.start(sheet);
                writer.append(sheet, rows);
                writer.finish(outputStream);
            }
        };
        return excelDownload.ok(new ExcelWorkbook("excel.file.people", body));
    }

    private static java.util.Map<String, Integer> readColumns(Row header, DataFormatter formatter) {
        java.util.Map<String, Integer> columns = new java.util.LinkedHashMap<>();
        for (int i = 0; i < header.getLastCellNum(); i++) {
            Cell cell = header.getCell(i);
            String text = cell == null ? "" : formatter.formatCellValue(cell).trim();
            String normalized = normalizeHeader(text);
            if (HEADERS.contains(normalized)) {
                if (columns.putIfAbsent(normalized, i) != null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate Excel column: " + text);
                }
            } else if (!text.isBlank() && !(i == 0 && text.matches("\\d+"))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unexpected Excel column: " + text);
            }
        }
        if (!columns.keySet().containsAll(HEADERS)) {
            java.util.List<String> missing = HEADERS.stream().filter(name -> !columns.containsKey(name)).toList();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing Excel columns: " + String.join(", ", missing));
        }
        return columns;
    }

    private static String normalizeHeader(String header) {
        return header.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private static String value(Row row, java.util.Map<String, Integer> columns, String name, DataFormatter formatter) {
        int column = columns.get(name);
        Cell cell = row.getCell(column);
        String value = cell == null ? "" : formatter.formatCellValue(cell).trim();
        if (value.isEmpty()) throw new IllegalArgumentException("column '" + name + "' is required");
        return value;
    }

    private static LocalDate readDate(Cell cell, DataFormatter formatter) {
        if (cell == null || formatter.formatCellValue(cell).isBlank()) throw new IllegalArgumentException("date is required");
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        String value = formatter.formatCellValue(cell).trim();
        for (DateTimeFormatter format : DATE_FORMATS) {
            try { return LocalDate.parse(value, format); } catch (DateTimeParseException ignored) { }
        }
        throw new IllegalArgumentException("invalid date '" + value + "'");
    }

    private static boolean isBlank(Row row, java.util.Map<String, Integer> columns, DataFormatter formatter) {
        for (int i : columns.values()) {
            Cell cell = row.getCell(i);
            if (cell != null && !formatter.formatCellValue(cell).isBlank()) return false;
        }
        return true;
    }
}
