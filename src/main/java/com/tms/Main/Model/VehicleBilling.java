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
    @Column(name = "id")
    private Long id;

    @Column(name = "vehicle_no", nullable = false)
    private String vehicleNo;

    @Column(name = "vehicle_type")
    private String vehicleType;

    @Column(name = "driver_name")
    private String driverName;

    @Column(name = "driver_mob_no", length = 20)
    private String driverMobNo;
}
