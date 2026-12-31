package com.tms.Main.Dto;

import com.tms.Main.enumData.LrType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Scalar fields are replaced. A null list or vehicleBilling means "leave unchanged".
public record LrUpdateDTO(
        @NotNull Long version,
        @NotNull Long companyId,
        @NotNull LocalDate lrDate,
        @NotBlank @Size(max = 100) String lrNo,
        @NotNull LrType lrType,
        @NotNull Long vehicleId,
        Long tripId,
        @Valid VehicleBillingRequest vehicleBilling,

        String fromCity,
        String toCity,

        String consigneeName,
        String consigneeAddress,
        String consigneeAddressLn1,
        String consigneeAddressLn2,
        @Size(max = 20) String consigneeGstNo,

        String consignorName,
        String consignorAddress,
        String consignorAddressLn1,
        String consignorAddressLn2,
        @Size(max = 20) String consignorGstNo,

        @PositiveOrZero BigDecimal netWeight,
        @PositiveOrZero BigDecimal grossWeight,
        @PositiveOrZero BigDecimal tareWeight,

        List<@NotNull @Valid Material> materials,
        List<@NotNull @Valid EwayBill> ewayBills,
        List<@NotNull @Valid Invoice> invoices
) {
    public LrUpdateDTO {
        lrNo = lrNo == null ? null : lrNo.trim();
    }

    // A null id adds a row; an existing id updates that row
    public record Material(
            Long materialId,
            @Size(max = 100) String packageType,
            String description,
            @PositiveOrZero Integer totalPackage,
            @PositiveOrZero BigDecimal netWeight,
            @PositiveOrZero BigDecimal grossWeight,
            @PositiveOrZero BigDecimal amount
    ) {}

    public record EwayBill(
            Long ewayBillId,
            @Size(max = 100) String billNo,
            LocalDate billDate,
            LocalDate billValidUpto
    ) {}

    public record Invoice(
            Long invoiceId,
            String invoiceNo,
            LocalDate invoiceDate,
            @PositiveOrZero BigDecimal value
    ) {}
}