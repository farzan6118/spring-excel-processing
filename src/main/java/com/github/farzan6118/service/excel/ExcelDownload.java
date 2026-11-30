package com.github.farzan6118.service.excel;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class ExcelDownload {

    public static final String XLSX_VALUE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final MediaType xlsx = MediaType.parseMediaType(XLSX_VALUE);
    private final MessageSource messageSource;

    public ResponseEntity<StreamingResponseBody> ok(ExcelWorkbook workbook) {
        String filename = messageSource.getMessage(
                workbook.fileKey(), null, workbook.fileKey(), LocaleContextHolder.getLocale());
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(xlsx)
                .body(workbook.body());
    }
}
