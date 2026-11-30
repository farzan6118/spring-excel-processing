package com.github.farzan6118.service;

import com.github.farzan6118.controller.UploadResult;
import com.github.farzan6118.entity.dto.request.PersonRecordExportFilter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

public interface ExcelService {
    ResponseEntity<UploadResult> uploadExcel(MultipartFile file);
    ResponseEntity<StreamingResponseBody> exportExcel(PersonRecordExportFilter filter);
}
