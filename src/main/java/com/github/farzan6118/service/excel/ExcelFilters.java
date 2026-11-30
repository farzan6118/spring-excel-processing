package com.github.farzan6118.service.excel;

import com.github.farzan6118.entity.dto.request.ExcelListRequestDto;
import com.github.farzan6118.entity.dto.request.PagedListRequestDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class ExcelFilters {

    public PagedListRequestDto list(ExcelListRequestDto request) {
        PagedListRequestDto dto = new PagedListRequestDto();
        if (request != null) {
            dto.setSortBy(request.getSortBy());
            dto.setSortDirection(request.getSortDirection());
        }
        return dto;
    }

    public <S, T> T copy(S source, Class<T> type) {
        T target = BeanUtils.instantiateClass(type);
        if (source != null) {
            BeanUtils.copyProperties(source, target);
        }
        return target;
    }
}
