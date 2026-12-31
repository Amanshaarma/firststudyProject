package com.tms.Main.Service;

import com.tms.Main.Dto.LrRequestDTO;
import com.tms.Main.Dto.LrResponseDTO;
import com.tms.Main.Dto.LrUpdateDTO;
import com.tms.Main.Model.Trip;
import com.tms.Main.util.PageableResponse;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface LrBookService {

    LrResponseDTO getLrById(Long lrId, Long companyId);

    PageableResponse getAll(Long companyId, LocalDate from, LocalDate to, Long vehicleId,
                          boolean withoutTrip, List<String> fields,
                          Integer page, Integer size);

    @Transactional
    Long createLr(LrRequestDTO request);

    @Transactional
    Long updateLr(Long lrId, LrUpdateDTO request);

    @Transactional
    boolean updateLrBookTripId(Trip trip, List<Long> lrBookIds);

    void deleteLr(Long lrId, Long companyId, Long version);
}
