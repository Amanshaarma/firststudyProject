package com.tms.Main.Dto;

import com.tms.Main.enumData.LrType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record LrRequestDTO(

        @NotNull Long companyId,
        @NotNull LocalDate lrDate,
        @NotBlank @Size(max = 100) String lrNo,
        @NotNull LrType lrType,
        @NotNull Long vehicleId,

        String fromCity,
        String toCity,

        // Consignee
        String consigneeName,
        String consigneeAddress,

        @Size(max = 255)
        String consigneeAddressLn1,

        @Size(max = 255)
        String consigneeAddressLn2,

        // Optional: empty, or a 15-character GSTIN in upper case
        @Pattern(
                regexp = "^$|^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$",
                message = "Invalid GSTIN"
        )
        String consigneeGstNo,

        // Consignor
        String consignorName,
        String consignorAddress,
        @Size(max = 255)
        String consignorAddressLn1,

        @Size(max = 255)
        String consignorAddressLn2,

        // Optional: empty, or a 15-character GSTIN in upper case
        @Pattern(
                regexp = "^$|^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$",
                message = "Invalid GSTIN"
        )
        String consignorGstNo,

        // Weights
        @PositiveOrZero BigDecimal netWeight,
        @PositiveOrZero BigDecimal grossWeight,
        @PositiveOrZero BigDecimal tareWeight,


        Long tripId,
        @Valid VehicleBillingRequest vehicleBilling,

        // Children
        List<@NotNull @Valid Material> materials,
        List<@NotNull @Valid EwayBill> ewayBills,
        List<@NotNull @Valid Invoice> invoices
) {

    public LrRequestDTO {
        lrNo = lrNo == null ? null : lrNo.trim();
        materials = materials == null ? List.of() : materials;
        ewayBills = ewayBills == null ? List.of() : ewayBills;
        invoices = invoices == null ? List.of() : invoices;
    }

    public record Material(
            @Size(max = 100) String packageType,
            String description,
            @PositiveOrZero Integer totalPackage,
            @PositiveOrZero BigDecimal netWeight,
            @PositiveOrZero BigDecimal grossWeight,
            @PositiveOrZero BigDecimal amount
    ) {}

    public record EwayBill(
            @Size(max = 100) String billNo,
            LocalDate billDate,
            LocalDate billValidUpto
    ) {}

    public record Invoice(
            String invoiceNo,
            LocalDate invoiceDate,
            @PositiveOrZero BigDecimal value
    ) {}
}