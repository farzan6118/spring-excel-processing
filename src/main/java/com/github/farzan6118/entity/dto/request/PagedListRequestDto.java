package com.github.farzan6118.entity.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Sort;

@Getter
@Setter
public class PagedListRequestDto {

    @NotNull(message = "{page.size.not.null}")
    @Min(value = 1, message = "{page.size.min}")
    private Integer pageSize;

    @NotNull(message = "{page.number.not.null}")
    @Min(value = 0, message = "{page.number.min}")
    private Integer pageNumber;

    private String sortBy;

    private Sort.Direction sortDirection;
}
