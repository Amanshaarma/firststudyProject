package com.tms.Main.Repository;

import com.tms.Main.util.PageableResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface LrBookRepositoryCustom {

    PageableResponse findColumns(Long companyId, LocalDate from,
                               LocalDate to, Long vehicleId,
                               boolean withoutTrip, List<String> fields,
                               Integer page, Integer size);
}
