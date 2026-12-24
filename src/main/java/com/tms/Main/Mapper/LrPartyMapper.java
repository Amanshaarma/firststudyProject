package com.tms.Main.Mapper;

import com.tms.Main.Dto.LrPartyRequestDto;
import com.tms.Main.Dto.LrPartyResponseDto;
import com.tms.Main.Model.LrParty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LrPartyMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    LrParty toEntity(LrPartyRequestDto request);

    // For your update method: copies the request onto an existing party
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "companyId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(LrPartyRequestDto request, @MappingTarget LrParty party);

    LrPartyResponseDto toResponse(LrParty party);

    // MapStruct applies this to String fields: trims, and turns blank into null
    default String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}