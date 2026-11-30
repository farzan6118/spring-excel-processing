package com.github.farzan6118.controller;

import com.github.farzan6118.service.ExcelService;
import com.github.farzan6118.entity.dto.request.PersonRecordExportFilter;
import io.swagger.v3.oas.annotations.Operation;
import org.springdoc.core.annotations.ParameterObject;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api/v1/excel")
@RequiredArgsConstructor
public class ExcelController {

    private final ExcelService excelService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadResult> uploadExcel(@RequestPart("file") MultipartFile file) {
        return excelService.uploadExcel(file);
    }

    @GetMapping(value = "/export", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Export filtered records to Excel",
            description = "All filters are optional and combine with AND. With no filters, all records are exported. Results default to sorting by id in ascending order.")
    public ResponseEntity<org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody> exportExcel(
            @ParameterObject @ModelAttribute PersonRecordExportFilter filter) {
        return excelService.exportExcel(filter);
    }
}
