package com.tms.Main.Repository;

import com.tms.Main.Model.VehicleBilling;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleBillingRepository
        extends JpaRepository<VehicleBilling, Long> {

    boolean existsByVehicleNo(String vehicleNo);

    boolean existsByVehicleNoAndIdNot(String vehicleNo, Long id);
}