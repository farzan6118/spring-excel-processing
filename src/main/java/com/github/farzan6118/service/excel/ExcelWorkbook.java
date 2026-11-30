package com.github.farzan6118.service.excel;

import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

public record ExcelWorkbook(String fileKey, StreamingResponseBody body) {
}
