package com.github.farzan6118.service.excel;

import java.util.function.Function;

public record ExcelColumn<T>(String headerKey, Function<T, Object> value) {
}
