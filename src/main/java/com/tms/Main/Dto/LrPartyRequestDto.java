package com.tms.Main.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LrPartyRequestDto(

        @NotNull(message = "Company id is required")
        @Positive(message = "Company id must be positive")
        Long companyId,

        @NotBlank(message = "Party name is required")
        @Size(max = 150)
        String partyName,

        String address,

        @Size(max = 255)
        String addressLn1,

        @Size(max = 255)
        String addressLn2,

        // Optional: empty, or a 15-character GSTIN in upper case
        @Pattern(
                regexp = "^$|^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$",
                message = "Invalid GSTIN"
        )
        String gstNo,

        @Size(max = 50)
        String state,

        @Size(max = 100)
        String contactPerson,

        // Optional: empty, or 10 to 15 digits with an optional leading +
        @Size(max = 15)
        @Pattern(regexp = "^$|^\\+?[0-9]{10,15}$", message = "Invalid mobile number")
        String mobileNo
) {
    // Trim before validation, so stored values match the TRIM() unique index
    public LrPartyRequestDto {
        partyName = partyName == null ? null : partyName.trim();
    }
}