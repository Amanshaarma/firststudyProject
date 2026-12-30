package com.tms.Main.Dto;

import lombok.Data;

@Data
public class VehicleBillingResponse {

    private Long id;
    private String vehicleNo;
    private String vehicleType;
    private String driverName;
    private String driverMobNo;
}