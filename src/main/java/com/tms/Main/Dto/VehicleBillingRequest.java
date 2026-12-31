package com.tms.Main.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class VehicleBillingRequest {

    @NotBlank(message = "Vehicle number is required")
    private String vehicleNo;

    private String vehicleType;

    private String driverName;

    @Pattern(regexp = "^$|^[0-9]{10}$",
            message = "Mobile number must contain 10 digits")
    private String driverMobNo;
}