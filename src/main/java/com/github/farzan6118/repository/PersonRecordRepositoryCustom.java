package com.github.farzan6118.repository;

import com.github.farzan6118.entity.PersonRecord;
import com.github.farzan6118.entity.dto.request.PersonRecordExportFilter;

import java.util.List;

public interface PersonRecordRepositoryCustom {
    List<PersonRecord> findForExport(PersonRecordExportFilter filter);
}
