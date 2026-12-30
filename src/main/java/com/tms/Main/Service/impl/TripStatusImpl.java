package com.tms.Main.Service.impl;

import com.tms.Main.Dto.TripStatusRequest;
import com.tms.Main.Mapper.TripStatusMapper;
import com.tms.Main.Model.Trip;
import com.tms.Main.Model.TripStatus;
import com.tms.Main.Repository.TripStatusRepository;
import com.tms.Main.Service.TripStatusService;
import com.tms.Main.enumData.StatusType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class TripStatusImpl implements TripStatusService {

    private static final int MAX_STATUSES = 4;

    private final TripStatusRepository repository;
    private final TripStatusMapper mapper;

    @Override
    @Transactional
    public void create(
            Trip trip,
            TripStatusRequest ulPoint,
            TripStatusRequest tripCompleted,
            TripStatusRequest podRcv,
            TripStatusRequest podSubmit) {

        Objects.requireNonNull(trip, "Trip must not be null");
        Objects.requireNonNull(trip.getTripId(), "Trip ID must not be null");
        Objects.requireNonNull(trip.getCompanyId(), "Company ID must not be null");

        List<TripStatus> statuses = new ArrayList<>(MAX_STATUSES);

        addStatus(statuses, trip, ulPoint, StatusType.UL_POINT);
        addStatus(statuses, trip, tripCompleted, StatusType.TRIP_COMPLETED);
        addStatus(statuses, trip, podRcv, StatusType.POD_RECEIVED);
        addStatus(statuses, trip, podSubmit, StatusType.POD_SUBMITTED);

        if (statuses.isEmpty()) {
            log.debug("No trip statuses provided for tripId={}", trip.getTripId());
            return;
        }
        log.debug("All status {}",statuses);

        repository.saveAll(statuses);

        log.debug(
                "Successfully created {} statuses for tripId={}",
                statuses.size(),
                trip.getTripId()
        );
    }

    private void addStatus(
            List<TripStatus> statuses,
            Trip trip,
            TripStatusRequest request,
            StatusType statusType) {

        if (request == null) {
            return;
        }

        TripStatus status = mapper.toEntity(request);

        status.setDate(request.getStatusDate());
        status.setCompanyId(trip.getCompanyId());
        status.setTripId(trip.getTripId());
        status.setStatusType(statusType);

        statuses.add(status);
    }
}