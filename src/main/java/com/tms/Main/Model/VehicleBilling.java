package com.tms.Main.Model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehicle_billing")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleBilling {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehicle_no", nullable = false)
    private String vehicleNo;

    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;

    @Column(name = "driver_name", nullable = false)
    private String driverName;

    @Column(name = "driver_mob_no", nullable = false, length = 20)
    private String driverMobNo;
}
