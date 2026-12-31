package com.tms.Main.Dto;

import com.tms.Main.Model.LrBook;
import com.tms.Main.Model.LrEwayBills;
import com.tms.Main.Model.LrInvoices;
import com.tms.Main.Model.LrMaterials;
import com.tms.Main.enumData.LrType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

public record LrResponseDTO(
        Long lrId,
        Long version,
        Long companyId,
        LocalDate lrDate,
        String lrNo,
        LrType lrType,
        Long vehicleId,
        Long tripId,
        VehicleBillingResponse vehicleBilling,

        String fromCity,
        String toCity,

        String consigneeName,
        String consigneeAddress,
        String consigneeAddressLn1,
        String consigneeAddressLn2,
        String consigneeGstNo,

        String consignorName,
        String consignorAddress,
        String consignorAddressLn1,
        String consignorAddressLn2,
        String consignorGstNo,

        BigDecimal netWeight,
        BigDecimal grossWeight,
        BigDecimal tareWeight,

        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,

        List<Material> materials,
        List<EwayBill> ewayBills,
        List<Invoice> invoices
) {

    public record Material(Long materialId, String packageType, String description,
                           Integer totalPackage, BigDecimal netWeight,
                           BigDecimal grossWeight, BigDecimal amount) {}

    public record EwayBill(Long ewayBillId, String billNo,
                           LocalDate billDate, LocalDate billValidUpto) {}

    public record Invoice(Long invoiceId, String invoiceNo,
                          LocalDate invoiceDate, BigDecimal value) {}

    // Call inside a transaction: this reads lazy relations
    public static LrResponseDTO from(LrBook lr, VehicleBillingResponse billing) {
        return new LrResponseDTO(
                lr.getLrId(), lr.getVersion(), lr.getCompany().getCompanyId(),
                lr.getLrDate(), lr.getLrNo(), lr.getLrType(),
                lr.getVehicle().getVehicleId(),
                lr.getTrip() == null ? null : lr.getTrip().getTripId(),
                billing,
                lr.getFromCity(), lr.getToCity(),
                lr.getConsigneeName(), lr.getConsigneeAddress(),
                lr.getConsigneeAddressLn1(), lr.getConsigneeAddressLn2(),
                lr.getConsigneeGstNo(),
                lr.getConsignorName(), lr.getConsignorAddress(),
                lr.getConsignorAddressLn1(), lr.getConsignorAddressLn2(),
                lr.getConsignorGstNo(),
                lr.getNetWeight(), lr.getGrossWeight(), lr.getTareWeight(),
                lr.getCreatedAt(), lr.getUpdatedAt(),
                lr.getMaterials().stream()
                        .sorted(Comparator.comparing(LrMaterials::getMaterialId))
                        .map(m -> new Material(m.getMaterialId(), m.getPackageType(),
                                m.getDescription(), m.getTotalPackage(),
                                m.getNetWeight(), m.getGrossWeight(), m.getAmount()))
                        .toList(),
                lr.getEwayBills().stream()
                        .sorted(Comparator.comparing(LrEwayBills::getEwayBillId))
                        .map(e -> new EwayBill(e.getEwayBillId(), e.getBillNo(),
                                e.getBillDate(), e.getBillValidUpto()))
                        .toList(),
                lr.getInvoices().stream()
                        .sorted(Comparator.comparing(LrInvoices::getInvoiceId))
                        .map(i -> new Invoice(i.getInvoiceId(), i.getInvoiceNo(),
                                i.getInvoiceDate(), i.getValue()))
                        .toList());
    }
}