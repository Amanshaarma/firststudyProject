package com.tms.Main.Repository.Impl;

import com.tms.Main.Model.LrBook;
import com.tms.Main.Repository.LrBookRepositoryCustom;
import com.tms.Main.util.PageableResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

@RequiredArgsConstructor
public class LrBookRepositoryImpl implements LrBookRepositoryCustom {

    // API field name -> entity path. Only these can be requested.
    private static final Map<String, String> COLUMNS = new LinkedHashMap<>();

    static {
        for (String f : List.of("lrId", "version", "lrNo", "lrDate", "lrType",
                "fromCity", "toCity",
                "consigneeName", "consigneeAddress", "consigneeAddressLn1",
                "consigneeAddressLn2", "consigneeGstNo",
                "consignorName", "consignorAddress", "consignorAddressLn1",
                "consignorAddressLn2", "consignorGstNo",
                "netWeight", "grossWeight", "tareWeight",
                "createdAt", "updatedAt")) {
            COLUMNS.put(f, f);
        }
        COLUMNS.put("vehicleId", "vehicle.vehicleId");
        COLUMNS.put("tripId", "trip.tripId");
        COLUMNS.put("billingVehicleNo", "vehicleBilling.vehicleNo");
        COLUMNS.put("vehicleType", "vehicleBilling.vehicleType");
        COLUMNS.put("driverName", "vehicleBilling.driverName");
        COLUMNS.put("driverMobNo", "vehicleBilling.driverMobNo");
    }

    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 500;

    private final EntityManager entityManager;

    @Override
    public PageableResponse findColumns(Long companyId, LocalDate from,
                                      LocalDate to, Long vehicleId,
                                      boolean withoutTrip, List<String> fields,
                                      Integer page, Integer size) {
        boolean paged = page != null || size != null;
        int pageNo = page == null ? 0 : page;
        int pageSize = size == null ? DEFAULT_SIZE : size;
        if (paged && (pageNo < 0 || pageSize < 1 || pageSize > MAX_SIZE
                || (long) pageNo * pageSize > Integer.MAX_VALUE)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page must be 0 or more and size between 1 and " + MAX_SIZE);
        }

        Set<String> selected = new LinkedHashSet<>();
        selected.add("lrId"); // always returned
        if (fields == null || fields.isEmpty()) {
            selected.addAll(COLUMNS.keySet());
        } else {
            fields.forEach(f -> selected.add(f.trim()));
        }

        List<String> unknown = selected.stream()
                .filter(f -> !COLUMNS.containsKey(f)).toList();
        if (!unknown.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unknown fields: " + unknown);
        }

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<LrBook> root = query.from(LrBook.class);

        Map<String, Join<Object, Object>> joins = new HashMap<>();
        Function<String, Path<?>> path = property -> {
            String[] parts = property.split("\\.");
            if (parts.length == 1) return root.get(parts[0]);
            // LEFT JOIN, so LRs without a trip or billing are not dropped
            return joins.computeIfAbsent(parts[0], n -> root.join(n, JoinType.LEFT))
                    .get(parts[1]);
        };

        query.multiselect(selected.stream()
                .<Selection<?>>map(f -> path.apply(COLUMNS.get(f)).alias(f))
                .toList());

        query.where(filters(cb, root, companyId, from, to, vehicleId, withoutTrip));
        query.orderBy(cb.desc(root.get("lrDate")), cb.desc(root.get("lrId")));

        var typedQuery = entityManager.createQuery(query);
        if (paged) {
            typedQuery.setFirstResult(pageNo * pageSize).setMaxResults(pageSize);
        }

        List<Map<String, Object>> items = typedQuery.getResultList().stream()
                .map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    selected.forEach(f -> item.put(f, row.get(f)));
                    return item;
                })
                .toList();

        if (!paged) {
            return new PageableResponse(items, null, null, items.size(),
                    items.isEmpty() ? 0 : 1);
        }

        long total = count(companyId, from, to, vehicleId, withoutTrip);
        int totalPages = (int) ((total + pageSize - 1) / pageSize);
        return new PageableResponse(items, pageNo, pageSize, total, totalPages);
    }

    private long count(Long companyId, LocalDate from, LocalDate to, Long vehicleId,
                       boolean withoutTrip) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<LrBook> root = query.from(LrBook.class);
        query.select(cb.count(root))
                .where(filters(cb, root, companyId, from, to, vehicleId, withoutTrip));
        return entityManager.createQuery(query).getSingleResult();
    }

    private Predicate[] filters(CriteriaBuilder cb, Root<LrBook> root, Long companyId,
                                LocalDate from, LocalDate to, Long vehicleId,
                                boolean withoutTrip) {
        List<Predicate> where = new ArrayList<>();
        where.add(cb.equal(root.get("company").get("companyId"), companyId));
        if (from != null) {
            where.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("lrDate"), from));
        }
        if (to != null) {
            where.add(cb.lessThanOrEqualTo(root.<LocalDate>get("lrDate"), to));
        }
        if (vehicleId != null) {
            where.add(cb.equal(root.get("vehicle").get("vehicleId"), vehicleId));
        }
        if (withoutTrip) {
            where.add(cb.isNull(root.get("trip")));
        }
        return where.toArray(Predicate[]::new);
    }
}