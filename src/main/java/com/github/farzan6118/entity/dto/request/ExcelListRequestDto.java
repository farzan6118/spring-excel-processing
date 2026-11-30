package com.github.farzan6118.entity.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Sort;

@Getter
@Setter
public class ExcelListRequestDto {

    private String sortBy;

    private Sort.Direction sortDirection;
}
