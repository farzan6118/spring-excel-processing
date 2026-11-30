package com.github.farzan6118.service.excel;

import com.github.farzan6118.entity.dto.response.UserReportResponseDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class ExcelSheets {
    public ExcelSheet<UserReportResponseDto> sampleOne() {
        return sheet("people",
                col("First Name", UserReportResponseDto::getFirstName),
                col("Last Name", UserReportResponseDto::getLastName),
                col("Gender", UserReportResponseDto::getGender),
                col("Country", UserReportResponseDto::getCountry),
                col("Age", UserReportResponseDto::getAge),
                col("Date", UserReportResponseDto::getDate),
                col("Id", UserReportResponseDto::getId),
                col("uuid", UserReportResponseDto::getUuid),
                col("check one", UserReportResponseDto::getCheckOne),
                col("check two", UserReportResponseDto::getCheckTwo));
    }

    @SafeVarargs
    private final <T> ExcelSheet<T> sheet(String name, ExcelColumn<T>... columns) {
        return new ExcelSheet<>("excel.sheet." + name, "excel.file." + name, List.of(columns));
    }

    private <T> ExcelColumn<T> col(String key, Function<T, Object> value) {
        return new ExcelColumn<>("excel.col." + key, value);
    }
}
