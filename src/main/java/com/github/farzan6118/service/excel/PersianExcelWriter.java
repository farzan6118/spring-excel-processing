package com.github.farzan6118.service.excel;

import org.apache.poi.common.usermodel.fonts.FontCharset;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.context.MessageSource;

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public final class PersianExcelWriter implements AutoCloseable {

    private final String fontName = "Tahoma";
    private final DateTimeFormatter dateTime = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
    private final DateTimeFormatter date = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private final MessageSource messageSource;
    private final Locale locale;
    private final SXSSFWorkbook workbook;
    private final CellStyle headerStyle;
    private final CellStyle cellStyle;
    private Sheet sheet;
    private int rowIndex;

    public PersianExcelWriter(MessageSource messageSource, Locale locale) {
        this.messageSource = messageSource;
        this.locale = locale == null ? Locale.forLanguageTag("fa") : locale;
        this.workbook = new SXSSFWorkbook(100);
        this.workbook.setCompressTempFiles(true);
        Font headerFont = createFont(true);
        Font bodyFont = createFont(false);
        this.headerStyle = headerStyle(headerFont);
        this.cellStyle = bodyStyle(bodyFont);
    }

    public <T> void start(ExcelSheet<T> spec) {
        String title = sanitizeSheetName(message(spec.sheetKey()));
        sheet = workbook.createSheet(title);
        sheet.setRightToLeft(true);
        sheet.createFreezePane(0, 1);
        Row header = sheet.createRow(0);
        header.setHeightInPoints(22);
        List<ExcelColumn<T>> columns = spec.columns();
        for (int i = 0; i < columns.size(); i++) {
            String headerTitle = message(columns.get(i).headerKey());
            Cell cell = header.createCell(i);
            cell.setCellStyle(headerStyle);
            cell.setCellValue(headerTitle);
            sheet.setColumnWidth(i, columnWidth(headerTitle));
        }
        rowIndex = 1;
    }

    public <T> void append(ExcelSheet<T> spec, List<T> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        appendValues(rows.stream().map(spec::values).toList());
    }

    public void appendValues(List<List<Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        for (List<Object> values : rows) {
            Row excelRow = sheet.createRow(rowIndex++);
            excelRow.setHeightInPoints(18);
            for (int i = 0; i < values.size(); i++) {
                Cell cell = excelRow.createCell(i);
                cell.setCellStyle(cellStyle);
                writeValue(cell, values.get(i));
            }
        }
    }

    public void finish(OutputStream out) throws IOException {
        workbook.write(out);
        out.flush();
    }

    @Override
    public void close() throws IOException {
        workbook.dispose();
        workbook.close();
    }

    private void writeValue(Cell cell, Object value) {
        if (value == null) {
            cell.setBlank();
            return;
        }
        if (value instanceof Boolean bool) {
            cell.setCellValue(message(bool ? "excel.yes" : "excel.no"));
            return;
        }
        if (value instanceof Number number && !(value instanceof Character)) {
            cell.setCellValue(number.doubleValue());
            return;
        }
        if (value instanceof LocalDateTime dateTime) {
            cell.setCellValue(this.dateTime.format(dateTime));
            return;
        }
        if (value instanceof LocalDate date) {
            cell.setCellValue(this.date.format(date));
            return;
        }
        if (value instanceof Collection<?> collection) {
            String joined = collection.stream()
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .collect(Collectors.joining("، "));
            if (joined.isBlank()) {
                cell.setBlank();
            } else {
                cell.setCellValue(joined);
            }
            return;
        }
        cell.setCellValue(String.valueOf(value));
    }

    private Font createFont(boolean bold) {
        Font font = workbook.createFont();
        font.setFontName(fontName);
        font.setCharSet(FontCharset.ARABIC.getNativeId());
        font.setFontHeightInPoints((short) 11);
        font.setBold(bold);
        return font;
    }

    private CellStyle headerStyle(Font font) {
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }

    private CellStyle bodyStyle(Font font) {
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private String message(String code) {
        return messageSource.getMessage(code, null, code, locale);
    }

    private String sanitizeSheetName(String name) {
        String cleaned = name.replaceAll("[\\\\/*?:\\[\\]]", " ").trim();
        if (cleaned.isBlank()) {
            cleaned = "sheet";
        }
        return cleaned.length() > 31 ? cleaned.substring(0, 31) : cleaned;
    }

    private int columnWidth(String header) {
        int chars = Math.max(12, header == null ? 12 : header.length() + 4);
        return Math.min(chars * 512, 255 * 256);
    }
}
