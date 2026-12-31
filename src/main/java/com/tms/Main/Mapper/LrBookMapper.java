package com.tms.Main.Mapper;

import com.tms.Main.Model.CompanyProfiles;
import com.tms.Main.Model.LrBook;
import com.tms.Main.Model.LrEwayBills;
import com.tms.Main.Model.LrInvoices;
import com.tms.Main.Model.LrMaterials;
import com.tms.Main.Model.Trip;
import com.tms.Main.Model.Vehicle;
import com.tms.Main.Model.VehicleBilling;
import com.tms.Main.Dto.LrRequestDTO;
import org.springframework.stereotype.Component;

@Component
public class LrBookMapper {

    // trip and vehicleBilling may be null
    public LrBook toEntity(LrRequestDTO request,
                           CompanyProfiles company,
                           Vehicle vehicle,
                           Trip trip,
                           VehicleBilling vehicleBilling) {

        LrBook lrBook = LrBook.builder()
                .company(company)
                .lrDate(request.lrDate())
                .lrNo(request.lrNo())
                .lrType(request.lrType())
                .vehicle(vehicle)
                .trip(trip)
                .vehicleBilling(vehicleBilling)
                .fromCity(request.fromCity())
                .toCity(request.toCity())
                .consigneeName(request.consigneeName())
                .consigneeAddress(request.consigneeAddress())
                .consigneeAddressLn1(request.consigneeAddressLn1())
                .consigneeAddressLn2(request.consigneeAddressLn2())
                .consigneeGstNo(request.consigneeGstNo())
                .consignorName(request.consignorName())
                .consignorAddress(request.consignorAddress())
                .consignorAddressLn1(request.consignorAddressLn1())
                .consignorAddressLn2(request.consignorAddressLn2())
                .consignorGstNo(request.consignorGstNo())
                .netWeight(request.netWeight())
                .grossWeight(request.grossWeight())
                .tareWeight(request.tareWeight())
                .build();

        request.materials().forEach(m -> lrBook.addMaterial(toMaterial(m)));
        request.ewayBills().forEach(e -> lrBook.addEwayBill(toEwayBill(e)));
        request.invoices().forEach(i -> lrBook.addInvoice(toInvoice(i)));

        return lrBook;
    }

    private LrMaterials toMaterial(LrRequestDTO.Material dto) {
        return LrMaterials.builder()
                .packageType(dto.packageType())
                .description(dto.description())
                .totalPackage(dto.totalPackage())
                .netWeight(dto.netWeight())
                .grossWeight(dto.grossWeight())
                .amount(dto.amount())
                .build();
    }

    private LrEwayBills toEwayBill(LrRequestDTO.EwayBill dto) {
        return LrEwayBills.builder()
                .billNo(dto.billNo())
                .billDate(dto.billDate())
                .billValidUpto(dto.billValidUpto())
                .build();
    }

    private LrInvoices toInvoice(LrRequestDTO.Invoice dto) {
        return LrInvoices.builder()
                .invoiceNo(dto.invoiceNo())
                .invoiceDate(dto.invoiceDate())
                .value(dto.value())
                .build();
    }
}