package com.tms.Main.Service;

import com.tms.Main.Dto.LedgerRequestDTO;
import com.tms.Main.Dto.LedgerResponseDTO;
import com.tms.Main.enumData.GroupType;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

//service/LedgerService.java
public interface LedgerService {
	LedgerResponseDTO addLedger(LedgerRequestDTO request);

	Page<Map<String, Object>> getAllLedgers(Long companyId, List<String> select, List<GroupType> groupTypes, int page,
			int size, boolean all);

	LedgerResponseDTO updateLedger(Long ledgerId, LedgerRequestDTO request);

	void deleteLedger(Long ledgerId);

	Map<String, Object> getLedgerById(Long ledgerId, List<String> select);
}
