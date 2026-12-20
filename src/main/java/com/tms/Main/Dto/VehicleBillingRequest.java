package com.tms.Main.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class VehicleBillingRequest {

    @NotBlank(message = "Vehicle number is required")
    private String vehicleNo;

    @NotBlank(message = "Vehicle type is required")
    private String vehicleType;

    @NotBlank(message = "Driver name is required")
    private String driverName;

    @NotBlank(message = "Driver mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$",
            message = "Mobile number must contain 10 digits")
    private String driverMobNo;
}