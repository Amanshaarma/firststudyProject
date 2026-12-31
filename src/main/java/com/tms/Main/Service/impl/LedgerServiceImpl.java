package com.tms.Main.Service.impl;

import com.tms.Main.Dto.LedgerRequestDTO;
import com.tms.Main.Dto.LedgerResponseDTO;
import com.tms.Main.Expection.ConflictException;
import com.tms.Main.Expection.ResourceNotFoundException;
import com.tms.Main.Mapper.LedgerMapper;
import com.tms.Main.Model.Group;
import com.tms.Main.Model.Ledger;
import com.tms.Main.Repository.CompanyRepository;
import com.tms.Main.Repository.GroupRepository;
import com.tms.Main.Repository.LedgerRepository;
import com.tms.Main.Service.LedgerService;
import com.tms.Main.enumData.GroupType;
import com.tms.Main.util.ValidColumns;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LedgerServiceImpl implements LedgerService {

    private static final String COLUMNS = "LEDGER_COLUMNS";

    private final LedgerRepository ledgerRepository;
    private final CompanyRepository companyRepository;
    private final GroupRepository groupRepository;
    private final LedgerMapper ledgerMapper;

    public LedgerServiceImpl(LedgerRepository ledgerRepository, CompanyRepository companyRepository,
                             GroupRepository groupRepository, LedgerMapper ledgerMapper) {
        this.ledgerRepository = ledgerRepository;
        this.companyRepository = companyRepository;
        this.groupRepository = groupRepository;
        this.ledgerMapper = ledgerMapper;
    }

    @Override
    public List<Map<String, Object>> getAllLedgers(Long companyId, List<String> select,
                                                   List<GroupType> groupTypes) {
        requireCompany(companyId);
        Set<String> fields = ValidColumns.resolveFields(select, COLUMNS);
        return ledgerRepository.findFieldsByCompanyId(companyId, fields, groupTypes);
    }

    @Override
    public Map<String, Object> getLedgerById(Long ledgerId, Long companyId, List<String> select) {
        requireCompany(companyId);
        Set<String> fields = ValidColumns.resolveFields(select, COLUMNS);
        return ledgerRepository.findFieldsByLedgerIdAndCompanyId(ledgerId, companyId, fields)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger not found: " + ledgerId));
    }

    @Override
    @Transactional
    public LedgerResponseDTO addLedger(LedgerRequestDTO request) {
        Long companyId = request.getCompanyId();
        requireCompany(companyId);
        Group group = requireGroup(request.getGroupId(), companyId);

        String name = request.getLedgerName().trim();
        if (ledgerRepository.existsByCompanyIdAndLedgerNameIgnoreCase(companyId, name)) {
            throw new ConflictException("Ledger already exists: " + name);
        }

        Ledger ledger = ledgerMapper.toEntity(request);
        ledger.setCompanyId(companyId);
        apply(ledger, request, group, name);
        return ledgerMapper.toDTO(ledgerRepository.saveAndFlush(ledger));
    }

    @Override
    @Transactional
    public LedgerResponseDTO updateLedger(Long ledgerId, LedgerRequestDTO request) {
        Long companyId = request.getCompanyId();
        Ledger ledger = requireLedger(ledgerId, companyId);
        Group group = requireGroup(request.getGroupId(), companyId);

        String name = request.getLedgerName().trim();
        if (ledgerRepository.existsByCompanyIdAndLedgerNameIgnoreCaseAndLedgerIdNot(companyId, name, ledgerId)) {
            throw new ConflictException("Ledger already exists: " + name);
        }

        apply(ledger, request, group, name);
        // flush now so that updatedAt and constraint errors are reflected in this request
        return ledgerMapper.toDTO(ledgerRepository.saveAndFlush(ledger));
    }


    @Override
    @Transactional
    public void deleteLedger(Long ledgerId,Long companyId) {
        ledgerRepository.delete(requireLedger(ledgerId, companyId));
    }

    private void requireCompany(Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new ResourceNotFoundException("Company not found: " + companyId);
        }
    }

    private Ledger requireLedger(Long ledgerId, Long companyId) {
        return ledgerRepository.findByLedgerIdAndCompanyId(ledgerId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger not found: " + ledgerId));
    }

    private Group requireGroup(Long groupId, Long companyId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + groupId));
        if (group.getCompanyProfile() == null
                || !group.getCompanyProfile().getCompanyId().equals(companyId)) {
            throw new ResourceNotFoundException("Group does not belong to company: " + companyId);
        }
        return group;
    }

    private void apply(Ledger ledger, LedgerRequestDTO request, Group group, String name) {
        ledger.setLedgerName(name);
        ledger.setGroup(group);
        ledger.setOpeningBalance(request.getOpeningBalance() != null ? request.getOpeningBalance() : BigDecimal.ZERO);
        ledger.setIsBillByBill(Boolean.TRUE.equals(request.getIsBillByBill()));
        ledger.setMailingName(request.getMailingName());
        ledger.setAddress(request.getAddress());
        ledger.setMobileNo(request.getMobileNo());
        ledger.setEmailId(request.getEmailId());
        ledger.setGstNo(request.getGstNo());
        ledger.setPanNo(request.getPanNo());
        ledger.setBankAcNo(request.getBankAcNo());
        ledger.setIfscCode(request.getIfscCode());
        ledger.setBankName(request.getBankName());
        ledger.setBankAcHolderName(request.getBankAcHolderName());
        ledger.setBranchName(request.getBranchName());
        ledger.setAddressLine1(request.getAddressLine1());
        ledger.setAddressLine2(request.getAddressLine2());
        ledger.setState(request.getState());
        ledger.setGstRegType(request.getGstRegType());
        ledger.setCountry(request.getCountry());
        ledger.setPinCode(request.getPinCode());
        ledger.setTypeOfLedger(request.getTypeOfLedger());
        ledger.setTaxType(request.getTaxType());
        ledger.setIsGstApplicable(request.getIsGstApplicable());
        ledger.setHsnSac(request.getHsnSac());
        ledger.setGstRate(request.getGstRate());
        ledger.setTypeOfSupply(request.getTypeOfSupply());
    }
}