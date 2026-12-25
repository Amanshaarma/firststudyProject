package com.tms.Main.Service;


import com.tms.Main.Dto.LrPartyRequestDto;
import com.tms.Main.Dto.LrPartyResponseDto;

import java.util.List;
import java.util.Map;

public interface LrPartyService {

    Map<String, Object> getById(Long id, Long companyId, List<String> fields);

    List<Map<String, Object>> getAll(Long companyId, List<String> fields);

    LrPartyResponseDto create(LrPartyRequestDto request);

    LrPartyResponseDto update(Long id, LrPartyRequestDto request);

    void delete(Long id, Long companyId);
}
