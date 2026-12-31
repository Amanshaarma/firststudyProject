package com.tms.Main.Service;

import com.tms.Main.Dto.LedgerRequestDTO;
import com.tms.Main.Dto.LedgerResponseDTO;
import com.tms.Main.enumData.GroupType;

import java.util.List;
import java.util.Map;

public interface LedgerService {

    LedgerResponseDTO addLedger(LedgerRequestDTO request);

    List<Map<String, Object>> getAllLedgers(Long companyId, List<String> select, List<GroupType> groupTypes);

    Map<String, Object> getLedgerById(Long ledgerId, Long companyId, List<String> select);

    LedgerResponseDTO updateLedger(Long ledgerId, LedgerRequestDTO request);

    void deleteLedger(Long ledgerId, Long companyId);
}
