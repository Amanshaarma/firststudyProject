package com.tms.Main.Repository.CustomRepositoryImpl;

import com.tms.Main.enumData.GroupType;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface LedgerRepositoryCustom {

    // fields must already be validated by ValidColumns.resolveFields
    List<Map<String, Object>> findFieldsByCompanyId(Long companyId, Set<String> fields, List<GroupType> groupTypes);

    Optional<Map<String, Object>> findFieldsByLedgerIdAndCompanyId(Long ledgerId, Long companyId, Set<String> fields);
}
