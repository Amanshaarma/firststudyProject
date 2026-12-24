package com.tms.Main.Dto;

import com.tms.Main.Model.LrParty;
import java.time.OffsetDateTime;

public record LrPartyResponseDto(
        Long id,
        Long companyId,
        String partyName,
        String address,
        String addressLn1,
        String addressLn2,
        String gstNo,
        String state,
        String contactPerson,
        String mobileNo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
