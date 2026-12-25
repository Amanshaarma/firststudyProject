package com.tms.Main.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface LrPartyRepositoryCustom {

    // fields must already be validated entity property names, without duplicates
    List<Map<String, Object>> findFieldsByCompanyId(Long companyId, List<String> fields);

    Optional<Map<String, Object>> findFieldsByIdAndCompanyId(Long id, Long companyId, List<String> fields);
}
