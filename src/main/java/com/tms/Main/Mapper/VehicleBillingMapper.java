package com.tms.Main.Mapper;


import com.tms.Main.Dto.VehicleBillingRequest;
import com.tms.Main.Dto.VehicleBillingResponse;
import com.tms.Main.Model.VehicleBilling;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VehicleBillingMapper {

    VehicleBilling toEntity(VehicleBillingRequest request);

    VehicleBillingResponse toResponse(VehicleBilling entity);

    void updateEntity(
            VehicleBillingRequest request,
            @MappingTarget VehicleBilling entity
    );
}
