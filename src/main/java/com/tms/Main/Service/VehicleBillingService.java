package com.tms.Main.Service;


import com.tms.Main.Dto.VehicleBillingRequest;
import com.tms.Main.Dto.VehicleBillingResponse;

import java.util.List;

public interface VehicleBillingService {

    VehicleBillingResponse create(VehicleBillingRequest request);

    VehicleBillingResponse getById(Long id);

    List<VehicleBillingResponse> getAll();

    VehicleBillingResponse update(Long id, VehicleBillingRequest request);

    void delete(Long id);
}
