package com.tms.Main.Service.impl;

import com.tms.Main.Dto.LrPartyRequestDto;
import com.tms.Main.Dto.LrPartyResponseDto;
import com.tms.Main.Expection.BadRequestException;
import com.tms.Main.Expection.ConflictException;
import com.tms.Main.Expection.ResourceNotFoundException;
import com.tms.Main.Mapper.LrPartyMapper;
import com.tms.Main.Model.LrParty;
import com.tms.Main.Repository.CompanyRepository;
import com.tms.Main.Repository.LrPartyRepository;
import com.tms.Main.Service.LrPartyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LrPartyServiceImpl implements LrPartyService {

    private final CompanyRepository companyProfileRepository;
    private final LrPartyRepository repository;
    private final LrPartyMapper mapper;

    // Only the response DTO's fields can be selected
    private static final List<String> ALLOWED_FIELDS =
            Arrays.stream(LrPartyResponseDto.class.getRecordComponents())
                    .map(RecordComponent::getName)
                    .toList();


    // GET BY ID
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getById(Long id, Long companyId, List<String> fields) {
        return repository.findFieldsByIdAndCompanyId(id, companyId, resolveFields(fields))
                .orElseThrow(() -> new ResourceNotFoundException("Party not found"));
    }

    // GET ALL
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAll(Long companyId, List<String> fields) {
        return repository.findFieldsByCompanyId(companyId, resolveFields(fields));
    }

    // CREATE
    @Override
    @Transactional
    public LrPartyResponseDto create(LrPartyRequestDto request) {
        // 1. Validate company
        companyProfileRepository.findById(request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + request.companyId()));

        if (repository.nameExists(request.companyId(), request.partyName(), null)) {
            throw new ConflictException(
                    "Lr party already exists: " + request.partyName());
        }

        LrParty party = mapper.toEntity(request);

        // Flush now so database constraint errors are raised here
        return mapper.toResponse(repository.saveAndFlush(party));
    }

    // UPDATE
    @Override
    @Transactional
    public LrPartyResponseDto update(Long id, LrPartyRequestDto request) {
        // Filtering by company stops one company editing another's party
        LrParty party = repository.findByIdAndCompanyId(id, request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Party not found"));

        if (repository.nameExists(request.companyId(), request.partyName(), id)) {
            throw new ConflictException("A party with this name already exists");
        }

        mapper.updateEntity(request, party);

        // Flush so updatedAt is set before the response is built
        return mapper.toResponse(repository.saveAndFlush(party));
    }

    // DELETE
    @Override
    @Transactional
    public void delete(Long id, Long companyId) {
        LrParty party = repository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Party not found"));

        repository.delete(party);
        // Flush now so foreign key errors are raised here
        repository.flush();
    }

    // --- Helpers ------------------------------------

    // No fields requested means all fields
    private List<String> resolveFields(List<String> fields) {
        if (fields == null) {
            return ALLOWED_FIELDS;
        }

        List<String> requested = fields.stream()
                .map(String::trim)
                .filter(field -> !field.isEmpty())
                .distinct()
                .toList();

        for (String field : requested) {
            if (!ALLOWED_FIELDS.contains(field)) {
                throw new BadRequestException("Unknown field: " + field + ". Allowed: " + ALLOWED_FIELDS);
            }
        }
        return requested.isEmpty() ? ALLOWED_FIELDS : requested;
    }
}