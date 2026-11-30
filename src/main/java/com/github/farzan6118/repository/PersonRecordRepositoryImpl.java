package com.github.farzan6118.repository;

import com.github.farzan6118.entity.PersonRecord;
import com.github.farzan6118.entity.dto.request.PersonRecordExportFilter;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Repository
public class PersonRecordRepositoryImpl implements PersonRecordRepositoryCustom {
    private final JPAQueryFactory queryFactory;
    private final PathBuilder<PersonRecord> record = new PathBuilder<>(PersonRecord.class, "personRecord");

    public PersonRecordRepositoryImpl(EntityManager entityManager) {
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    @Override
    public List<PersonRecord> findForExport(PersonRecordExportFilter filter) {
        PersonRecordExportFilter criteria = filter == null ? new PersonRecordExportFilter() : filter;
        BooleanBuilder where = new BooleanBuilder();
        contains(where, "firstName", criteria.getFirstName());
        contains(where, "lastName", criteria.getLastName());
        equalsIgnoreCase(where, "gender", criteria.getGender());
        equalsIgnoreCase(where, "country", criteria.getCountry());
        equalsIgnoreCase(where, "sourceId", criteria.getSourceId());
        if (criteria.getUuid() != null) where.and(record.getSimple("uuid", UUID.class).eq(criteria.getUuid()));
        if (criteria.getMinAge() != null) where.and(record.getNumber("age", Integer.class).goe(criteria.getMinAge()));
        if (criteria.getMaxAge() != null) where.and(record.getNumber("age", Integer.class).loe(criteria.getMaxAge()));
        dateRange(where, "date", criteria.getDateFrom(), criteria.getDateTo());
        dateRange(where, "checkOne", criteria.getCheckOneFrom(), criteria.getCheckOneTo());
        dateRange(where, "checkTwo", criteria.getCheckTwoFrom(), criteria.getCheckTwoTo());

        return queryFactory.selectFrom(record)
                .where(where)
                .orderBy(orderBy(criteria.getSortBy(), criteria.getSortDirection()))
                .fetch();
    }

    private void contains(BooleanBuilder where, String field, String value) {
        if (value != null && !value.isBlank()) {
            where.and(record.getString(field).containsIgnoreCase(value.trim()));
        }
    }

    private void equalsIgnoreCase(BooleanBuilder where, String field, String value) {
        if (value != null && !value.isBlank()) {
            where.and(record.getString(field).equalsIgnoreCase(value.trim()));
        }
    }

    private void dateRange(BooleanBuilder where, String field, LocalDate from, LocalDate to) {
        var path = record.getComparable(field, LocalDate.class);
        if (from != null) where.and(path.goe(from));
        if (to != null) where.and(path.loe(to));
    }

    private OrderSpecifier<?> orderBy(String sortBy, Sort.Direction requestedDirection) {
        String field = sortBy == null || sortBy.isBlank() ? "id" : sortBy.trim();
        Sort.Direction direction = requestedDirection == null ? Sort.Direction.ASC : requestedDirection;
        boolean ascending = direction == Sort.Direction.ASC;
        return switch (field.toLowerCase(Locale.ROOT)) {
            case "id" -> ascending ? record.getNumber("id", Long.class).asc() : record.getNumber("id", Long.class).desc();
            case "firstname" -> ascending ? record.getString("firstName").asc() : record.getString("firstName").desc();
            case "lastname" -> ascending ? record.getString("lastName").asc() : record.getString("lastName").desc();
            case "gender" -> ascending ? record.getString("gender").asc() : record.getString("gender").desc();
            case "country" -> ascending ? record.getString("country").asc() : record.getString("country").desc();
            case "age" -> ascending ? record.getNumber("age", Integer.class).asc() : record.getNumber("age", Integer.class).desc();
            case "date" -> ascending ? record.getComparable("date", LocalDate.class).asc() : record.getComparable("date", LocalDate.class).desc();
            case "sourceid" -> ascending ? record.getString("sourceId").asc() : record.getString("sourceId").desc();
            case "checkone" -> ascending ? record.getComparable("checkOne", LocalDate.class).asc() : record.getComparable("checkOne", LocalDate.class).desc();
            case "checktwo" -> ascending ? record.getComparable("checkTwo", LocalDate.class).asc() : record.getComparable("checkTwo", LocalDate.class).desc();
            default -> throw new IllegalArgumentException("Unsupported sortBy field: " + field);
        };
    }
}
