package com.github.farzan6118.repository;

import com.github.farzan6118.entity.PersonRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PersonRecordRepository extends JpaRepository<PersonRecord, Long>, PersonRecordRepositoryCustom {
    Optional<PersonRecord> findByUuid(UUID uuid);
    Optional<PersonRecord> findBySourceId(String sourceId);
}
