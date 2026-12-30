package com.tms.Main.Service.impl;

import com.tms.Main.Dto.VehicleBillingRequest;
import com.tms.Main.Dto.VehicleBillingResponse;
import com.tms.Main.Mapper.VehicleBillingMapper;
import com.tms.Main.Model.VehicleBilling;
import com.tms.Main.Repository.VehicleBillingRepository;
import com.tms.Main.Service.VehicleBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleBillingServiceImpl implements VehicleBillingService {

    private final VehicleBillingRepository repository;
    private final VehicleBillingMapper mapper;

    @Override
    public VehicleBillingResponse create(VehicleBillingRequest request) {

        VehicleBilling entity = mapper.toEntity(request);

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleBillingResponse getById(Long id) {

        VehicleBilling entity = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Vehicle billing not found: " + id));

        return mapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleBillingResponse> getAll() {

        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public VehicleBillingResponse update(Long id, VehicleBillingRequest request) {

        VehicleBilling entity = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Vehicle billing not found: " + id));

        mapper.updateEntity(request, entity);

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(Long id) {

        VehicleBilling entity = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Vehicle billing not found: " + id));

        repository.delete(entity);
    }
}
