package com.github.farzan6118.service.excel;

import java.util.List;

public record ExcelSheet<T>(String sheetKey, String fileKey, List<ExcelColumn<T>> columns) {

    public ExcelSheet {
        columns = List.copyOf(columns);
    }

    public List<Object> values(T row) {
        return columns.stream().map(column -> column.value().apply(row)).toList();
    }
}
