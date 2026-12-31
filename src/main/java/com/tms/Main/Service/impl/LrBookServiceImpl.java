package com.tms.Main.Service.impl;

import com.tms.Main.Dto.LrRequestDTO;
import com.tms.Main.Dto.LrResponseDTO;
import com.tms.Main.Dto.LrUpdateDTO;
import com.tms.Main.Expection.ConflictException;
import com.tms.Main.Expection.ResourceNotFoundException;
import com.tms.Main.Expection.UnprocessableContentException;
import com.tms.Main.Mapper.LrBookMapper;
import com.tms.Main.Mapper.VehicleBillingMapper;
import com.tms.Main.Model.*;
import com.tms.Main.Repository.CompanyRepository;
import com.tms.Main.Repository.LrBookRepository;
import com.tms.Main.Repository.TripsRepository;
import com.tms.Main.Repository.VehicleBillingRepository;
import com.tms.Main.Repository.VehicleRepository;
import com.tms.Main.Service.LrBookService;
import com.tms.Main.enumData.LrType;
import com.tms.Main.util.PageableResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LrBookServiceImpl implements LrBookService {

    private final LrBookRepository lrBookRepository;
    private final CompanyRepository companyRepository;
    private final VehicleRepository vehicleRepository;
    private final TripsRepository tripRepository;
    private final VehicleBillingRepository vehicleBillingRepository;
    private final LrBookMapper lrBookMapper;
    private final VehicleBillingMapper vehicleBillingMapper;
    private final EntityManager entityManager;


    @Override
    @Transactional(readOnly = true)
    public LrResponseDTO getLrById(Long lrId, Long companyId) {
        LrBook lr = lrBookRepository
                .findByLrIdAndCompany_CompanyId(lrId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("LR not found: " + lrId));

        return LrResponseDTO.from(
                lr, vehicleBillingMapper.toResponse(lr.getVehicleBilling()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageableResponse getAll(Long companyId, LocalDate from, LocalDate to,
                                   Long vehicleId, boolean withoutTrip,
                                   List<String> fields, Integer page, Integer size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "'from' date cannot be after 'to' date");
        }
        return lrBookRepository.findColumns(
                companyId, from, to, vehicleId, withoutTrip, fields, page, size);
    }

    @Override
    @Transactional
    public Long createLr(LrRequestDTO request) {
        CompanyProfiles company = find(companyRepository, request.companyId(), "Company");
        Vehicle vehicle = find(vehicleRepository, request.vehicleId(), "Vehicle");

        Trip trip = request.tripId() == null ? null
                : find(tripRepository, request.tripId(), "Trip");

        // Only own LRs need a unique number; market LRs may repeat
        if (request.lrType() == LrType.Own
                && lrBookRepository.existsLrNo(request.companyId(), request.lrNo(), LrType.Own)) {
            throw duplicateLrNo(request.lrNo());
        }

        // Billing is saved first so the LR can refer to its id
        VehicleBilling billing = request.vehicleBilling() == null ? null
                : vehicleBillingRepository.save(
                    vehicleBillingMapper.toEntity(request.vehicleBilling()));

        LrBook lrBook = lrBookMapper.toEntity(request, company, vehicle, trip, billing);

        // Cascade saves materials, e-way bills and invoices
        return lrBookRepository.save(lrBook).getLrId();
    }

    @Override
    @Transactional
    public Long updateLr(Long lrId, LrUpdateDTO request) {
        LrBook lr = lrBookRepository
                .findByLrIdAndCompany_CompanyId(lrId, request.companyId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "LR not found: " + lrId));

        if (!lr.getVersion().equals(request.version())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This LR was changed by someone else. Reload and try again");
        }
        // Bumps the version even when only child rows change
        entityManager.lock(lr, LockModeType.PESSIMISTIC_FORCE_INCREMENT);

        if (request.lrType() == LrType.Own && lrBookRepository.existsLrNoExcluding(
                request.companyId(), request.lrNo(), LrType.Own, lrId)) {
            throw duplicateLrNo(request.lrNo());
        }

        if (lr.getTrip() != null
                && !lr.getTrip().getTripId().equals(request.tripId())) {
            throw new ConflictException(
                    "This LR is linked to a trip. Unlink it from the trip first");
        }

        if (lr.getTrip() != null
                && !lr.getVehicle().getVehicleId().equals(request.vehicleId())) {
            throw new ConflictException(
                    "Can't changed the vehicle because this LR is linked to a trip. Unlink it from the trip first");
        }

        lr.setVehicle(find(vehicleRepository, request.vehicleId(), "Vehicle"));
        lr.setTrip(request.tripId() == null ? null
                : find(tripRepository, request.tripId(), "Trip"));
        lr.setLrDate(request.lrDate());
        lr.setLrNo(request.lrNo());
        lr.setLrType(request.lrType());
        lr.setFromCity(request.fromCity());
        lr.setToCity(request.toCity());
        lr.setConsigneeName(request.consigneeName());
        lr.setConsigneeAddress(request.consigneeAddress());
        lr.setConsigneeAddressLn1(request.consigneeAddressLn1());
        lr.setConsigneeAddressLn2(request.consigneeAddressLn2());
        lr.setConsigneeGstNo(request.consigneeGstNo());
        lr.setConsignorName(request.consignorName());
        lr.setConsignorAddress(request.consignorAddress());
        lr.setConsignorAddressLn1(request.consignorAddressLn1());
        lr.setConsignorAddressLn2(request.consignorAddressLn2());
        lr.setConsignorGstNo(request.consignorGstNo());
        lr.setNetWeight(request.netWeight());
        lr.setGrossWeight(request.grossWeight());
        lr.setTareWeight(request.tareWeight());

        if (request.vehicleBilling() != null) {
            if (lr.getVehicleBilling() == null) {
                lr.setVehicleBilling(vehicleBillingRepository.save(
                        vehicleBillingMapper.toEntity(request.vehicleBilling())));
            } else {
                vehicleBillingMapper.updateEntity(
                        request.vehicleBilling(), lr.getVehicleBilling());
            }
        }

        sync(lr.getMaterials(), request.materials(),
                LrMaterials::getMaterialId, LrUpdateDTO.Material::materialId,
                LrMaterials::new, (d, e) -> {
                    e.setPackageType(d.packageType());
                    e.setDescription(d.description());
                    e.setTotalPackage(d.totalPackage());
                    e.setNetWeight(d.netWeight());
                    e.setGrossWeight(d.grossWeight());
                    e.setAmount(d.amount());
                }, lr::addMaterial);

        sync(lr.getEwayBills(), request.ewayBills(),
                LrEwayBills::getEwayBillId, LrUpdateDTO.EwayBill::ewayBillId,
                LrEwayBills::new, (d, e) -> {
                    e.setBillNo(d.billNo());
                    e.setBillDate(d.billDate());
                    e.setBillValidUpto(d.billValidUpto());
                }, lr::addEwayBill);

        sync(lr.getInvoices(), request.invoices(),
                LrInvoices::getInvoiceId, LrUpdateDTO.Invoice::invoiceId,
                LrInvoices::new, (d, e) -> {
                    e.setInvoiceNo(d.invoiceNo());
                    e.setInvoiceDate(d.invoiceDate());
                    e.setValue(d.value());
                }, lr::addInvoice);

        try {
            lrBookRepository.flush();
        } catch (DataIntegrityViolationException e) {
            String cause = e.getMostSpecificCause().getMessage();
            if (cause != null && cause.contains("uq_lr_company_lr_own")) {
                throw duplicateLrNo(request.lrNo());
            }
            throw e;
        }
        return lr.getVersion();
    }

    // null: unchanged. Rows missing from the list are deleted (orphanRemoval).
    private <E, D> void sync(List<E> current, List<D> incoming,
                             Function<E, Long> entityId, Function<D, Long> dtoId,
                             Supplier<E> create, BiConsumer<D, E> copy, Consumer<E> add) {
        if (incoming == null) return;

        Map<Long, E> existing = new HashMap<>();
        current.forEach(e -> existing.put(entityId.apply(e), e));

        Set<Long> keep = new HashSet<>();
        for (D dto : incoming) {
            Long id = dtoId.apply(dto);
            if (id != null && (!existing.containsKey(id) || !keep.add(id))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid or repeated row id: " + id);
            }
        }
        current.removeIf(e -> !keep.contains(entityId.apply(e)));

        for (D dto : incoming) {
            Long id = dtoId.apply(dto);
            E entity = id == null ? create.get() : existing.get(id);
            copy.accept(dto, entity);
            if (id == null) add.accept(entity);
        }
    }

    @Transactional
    public boolean updateLrBookTripId(Trip trip, List<Long> lrBookIds) {

        if (trip == null || trip.getTripId() == null) {
            throw new UnprocessableContentException("Trip is required");
        }

        if (lrBookIds == null || lrBookIds.isEmpty()) {
            return true;
        }

        // Remove duplicate IDs
        List<Long> uniqueLrBookIds = lrBookIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // Find all LR books
        List<LrBook> lrBooks =
                lrBookRepository.findAllById(uniqueLrBookIds);

        // Make sure every requested LR was found
        if (lrBooks.size() != uniqueLrBookIds.size()) {

            Set<Long> foundIds = lrBooks.stream()
                    .map(LrBook::getLrId)
                    .collect(Collectors.toSet());

            List<Long> missingIds = uniqueLrBookIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();

            throw new ResourceNotFoundException(
                    "LR Book not found for IDs: " + missingIds
            );
        }

        // Update trip ID
        lrBooks.forEach(lrBook ->
                lrBook.setTrip(trip)
        );

        // Save all
        lrBookRepository.saveAll(lrBooks);

        return true;
    }

    @Override
    @Transactional
    public void deleteLr(Long lrId, Long companyId, Long version) {
        LrBook lr = lrBookRepository
                .findByLrIdAndCompany_CompanyId(lrId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("LR not found: " + lrId));

        if (!lr.getVersion().equals(version)) {
            throw new ConflictException(
                    "This LR was changed by someone else. Reload and try again");
        }

        if (lr.getTrip() != null) {
            throw new ConflictException(
                    "LR " + lr.getLrNo() + " is linked to a trip and cannot be deleted");
        }

        VehicleBilling billing = lr.getVehicleBilling();

        // Cascade removes materials, e-way bills and invoices
        lrBookRepository.delete(lr);
        lrBookRepository.flush();

        // Billing goes after the LR, because the LR row refers to it
        if (billing != null) {
            vehicleBillingRepository.delete(billing);
        }
    }

    // Helpers
    private ConflictException duplicateLrNo(String lrNo) {
        return new ConflictException("LR number " + lrNo + " already exists");
    }
    private <T> T find(JpaRepository<T, Long> repository, Long id, String name) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(name + " not found: " + id));
    }
}