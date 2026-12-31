package com.tms.Main.util;

import jakarta.persistence.criteria.Path;
import org.springframework.stereotype.Component;

import java.util.*;
@Component
public final class ValidColumns {

    private ValidColumns() {
        // Utility class
    }

    // =========================================================
    // LEDGER ENTITY
    // =========================================================

    public static final Map<String, String> LEDGER_COLUMNS_HM = orderedMap(
            "ledgerId", "ledgerId",
            "companyId", "companyId",
            "groupId", "group.groupId",
            "groupName", "group.groupName",
            "ledgerName", "ledgerName",
            "openingBalance", "openingBalance",
            "isBillByBill", "isBillByBill",
            "mailingName", "mailingName",
            "address", "address",
            "addressLine1", "addressLine1",
            "addressLine2", "addressLine2",
            "state", "state",
            "country", "country",
            "pinCode", "pinCode",
            "mobileNo", "mobileNo",
            "emailId", "emailId",
            "gstNo", "gstNo",
            "panNo", "panNo",
            "bankAcNo", "bankAcNo",
            "ifscCode", "ifscCode",
            "bankName", "bankName",
            "bankAcHolderName", "bankAcHolderName",
            "branchName", "branchName",
            "createdAt", "createdAt",
            "updatedAt", "updatedAt",
            "typeOfLedger", "typeOfLedger",
            "taxType", "taxType",
            "isGstApplicable", "isGstApplicable",
            "hsnSac", "hsnSac",
            "gstRate", "gstRate",
            "gstRegType", "gstRegType",
            "typeOfSupply", "typeOfSupply"
    );


    // =========================================================
    // GROUP ENTITY
    // =========================================================

    public static final Map<String, String> GROUP_COLUMNS_HM = orderedMap(
            "groupId", "groupId",
            "globalGroupId", "globalGroup.globalGroupId",
            "companyId", "companyProfile.companyId",
            "parentGroupId", "parentGroup.groupId",
            "groupName", "groupName",
            "groupType", "groupType",
            "createdAt", "createdAt",
            "updatedAt", "updatedAt",
            "isDefault", "isDefault"
    );


    // =========================================================
    // VEHICLE ENTITY
    // =========================================================

    public static final Map<String, String> VEHICLE_COLUMNS_HM = orderedMap(
            "vehicleId", "vehicleId",
            "companyId", "companyId",
            "vehicleNo", "vehicleNo",
            "vehicleType", "vehicleType",
            "ownerLedgerId", "ownerLedgerId",
            "ownerLedgerName", "ownerLedgerName",
            "createdAt", "createdAt",
            "updatedAt", "updatedAt"
    );


    // =========================================================
    // INDIAN CITIES ENTITY
    // =========================================================

    public static final Map<String, String> INDIAN_CITIES_COLUMNS_HM = orderedMap(
            "id", "id",
            "cityName", "cityName",
            "districtName", "districtName",
            "stateName", "stateName"
    );


    // =========================================================
    // ENTITY REGISTRY
    // =========================================================

    private static final Map<String, Map<String, String>> ENTITY_COLUMNS = Map.of(
            "LEDGER_COLUMNS", LEDGER_COLUMNS_HM,
            "GROUP_COLUMNS", GROUP_COLUMNS_HM,
            "VEHICLE_COLUMNS", VEHICLE_COLUMNS_HM,
            "INDIAN_CITIES_COLUMNS", INDIAN_CITIES_COLUMNS_HM
    );


    // =========================================================
    // GET ALLOWED COLUMN NAMES
    // =========================================================

    public static Set<String> getAllowedColumns(String entityName) {

        return Collections.unmodifiableSet(
                getColumnMap(entityName).keySet()
        );
    }


    // =========================================================
    // GET COLUMN MAPPING
    // =========================================================

    public static Map<String, String> getColumnMap(String entityName) {

        Map<String, String> columns = ENTITY_COLUMNS.get(entityName);

        if (columns == null) {
            throw new IllegalArgumentException(
                    "Invalid entity columns: " + entityName
            );
        }

        return columns;
    }


    // =========================================================
    // RESOLVE REQUESTED FIELDS
    // =========================================================

    public static Set<String> resolveFields(
            List<String> select,
            String entityName
    ) {

        Map<String, String> columns = getColumnMap(entityName);

        // If select is null or empty, return all allowed fields.
        if (select == null || select.isEmpty()) {
            return new LinkedHashSet<>(columns.keySet());
        }

        // Case-insensitive lookup.
        Map<String, String> normalizedColumns = new HashMap<>();

        columns.keySet().forEach(field ->
                normalizedColumns.put(
                        field.toLowerCase(Locale.ROOT),
                        field
                )
        );

        Set<String> requestedFields = new LinkedHashSet<>();
        List<String> invalidFields = new ArrayList<>();

        for (String field : select) {

            if (field == null || field.isBlank()) {
                invalidFields.add(String.valueOf(field));
                continue;
            }

            String normalizedField = field.trim()
                    .toLowerCase(Locale.ROOT);

            String validField = normalizedColumns.get(normalizedField);

            if (validField == null) {
                invalidFields.add(field);
            } else {
                requestedFields.add(validField);
            }
        }

        if (!invalidFields.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid fields: " + invalidFields +
                            ". Allowed fields: " + columns.keySet()
            );
        }

        return requestedFields;
    }


    // =========================================================
    // RESOLVE ENTITY PATHS
    // =========================================================

    public static Map<String, String> resolveEntityPaths(
            Set<String> fields,
            String entityName
    ) {

        Map<String, String> columns = getColumnMap(entityName);

        Map<String, String> resolvedPaths = new LinkedHashMap<>();

        for (String field : fields) {

            String entityPath = columns.get(field);

            if (entityPath == null) {
                throw new IllegalArgumentException(
                        "Invalid field: " + field
                );
            }

            resolvedPaths.put(field, entityPath);
        }

        return resolvedPaths;
    }


    // =========================================================
    // RESOLVE NESTED JPA PATH
    // =========================================================

    public static Path<?> resolveJpaPath(
            Path<?> root,
            String entityPath
    ) {

        Path<?> currentPath = root;

        for (String property : entityPath.split("\\.")) {
            currentPath = currentPath.get(property);
        }

        return currentPath;
    }


    // =========================================================
    // CREATE ORDERED IMMUTABLE MAP
    // =========================================================

    private static Map<String, String> orderedMap(String... values) {

        if (values.length % 2 != 0) {
            throw new IllegalArgumentException(
                    "Column mapping must contain key-value pairs"
            );
        }

        Map<String, String> map = new LinkedHashMap<>();

        for (int i = 0; i < values.length; i += 2) {

            String key = values[i];
            String value = values[i + 1];

            if (map.putIfAbsent(key, value) != null) {
                throw new IllegalArgumentException(
                        "Duplicate column mapping: " + key
                );
            }
        }

        return Collections.unmodifiableMap(map);
    }
}