package com.github.farzan6118.entity.dto.request;

import lombok.Getter;
import lombok.Setter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Schema(description = "Optional filters for the Excel export. Omit a filter to include all values for that field. Multiple filters are combined with AND.")
public class PersonRecordExportFilter {
    @Schema(description = "Case-insensitive partial match against first name.", example = "mar")
    private String firstName;

    @Schema(description = "Case-insensitive partial match against last name.", example = "hash")
    private String lastName;

    @Schema(description = "Case-insensitive exact match for gender.", example = "Female")
    private String gender;

    @Schema(description = "Case-insensitive exact match for country.", example = "United States")
    private String country;

    @Schema(description = "Inclusive lower bound for age.", example = "18")
    private Integer minAge;

    @Schema(description = "Inclusive upper bound for age.", example = "65")
    private Integer maxAge;

    @Schema(description = "Inclusive start date for the record date. Use ISO format yyyy-MM-dd.", example = "2015-01-01")
    private LocalDate dateFrom;

    @Schema(description = "Inclusive end date for the record date. Use ISO format yyyy-MM-dd.", example = "2017-12-31")
    private LocalDate dateTo;

    @Schema(description = "Case-insensitive exact match for the unique source ID imported from the Excel Id column.", example = "1562")
    private String sourceId;

    @Schema(description = "Exact match for the record UUID.", example = "ff0813b0-c084-4951-9e48-ba80c86e3e90")
    private UUID uuid;

    @Schema(description = "Inclusive start date for check one. Use ISO format yyyy-MM-dd.", example = "2015-01-01")
    private LocalDate checkOneFrom;

    @Schema(description = "Inclusive end date for check one. Use ISO format yyyy-MM-dd.", example = "2017-12-31")
    private LocalDate checkOneTo;

    @Schema(description = "Inclusive start date for check two. Use ISO format yyyy-MM-dd.", example = "2015-01-01")
    private LocalDate checkTwoFrom;

    @Schema(description = "Inclusive end date for check two. Use ISO format yyyy-MM-dd.", example = "2017-12-31")
    private LocalDate checkTwoTo;

    @Schema(description = "Sort results by a supported record field: id, firstName, lastName, gender, country, age, date, sourceId, checkOne, or checkTwo.", defaultValue = "id", example = "age")
    private String sortBy = "id";

    @Schema(description = "Sort direction. Defaults to ascending.", defaultValue = "ASC", allowableValues = {"ASC", "DESC"})
    private Sort.Direction sortDirection = Sort.Direction.ASC;
}
