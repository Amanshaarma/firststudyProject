package com.tms.Main.Repository.CustomRepositoryImpl;

import com.tms.Main.Model.Ledger;
import com.tms.Main.enumData.GroupType;
import com.tms.Main.util.ValidColumns;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;

import java.util.*;

public class LedgerRepositoryCustomImpl implements LedgerRepositoryCustom {

    private static final String ENTITY = "LEDGER_COLUMNS";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Map<String, Object>> findFieldsByCompanyId(Long companyId, Set<String> fields,
                                                           List<GroupType> groupTypes) {
        return select(companyId, null, fields, groupTypes);
    }

    @Override
    public Optional<Map<String, Object>> findFieldsByLedgerIdAndCompanyId(Long ledgerId, Long companyId,
                                                                          Set<String> fields) {
        return select(companyId, ledgerId, fields, null).stream().findFirst();
    }

    /** Selects only the requested columns, so no entity graph is ever loaded or serialized. */
    private List<Map<String, Object>> select(Long companyId, Long ledgerId, Set<String> fields,
                                             List<GroupType> groupTypes) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<Ledger> root = query.from(Ledger.class);
        Map<String, From<?, ?>> joins = new HashMap<>();

        List<Selection<?>> selections = new ArrayList<>();
        ValidColumns.resolveEntityPaths(fields, ENTITY)
                .forEach((field, path) -> selections.add(path(root, path, joins).alias(field)));

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("companyId"), companyId));
        if (ledgerId != null) {
            predicates.add(cb.equal(root.get("ledgerId"), ledgerId));
        }
        if (groupTypes != null && !groupTypes.isEmpty()) {
            predicates.add(path(root, "group.groupType", joins).in(groupTypes));
        }

        query.multiselect(selections)
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(root.get("ledgerName")), cb.asc(root.get("ledgerId")));

        return entityManager.createQuery(query).getResultList().stream()
                .map(tuple -> {
                    // LinkedHashMap keeps the requested order and allows null values
                    Map<String, Object> row = new LinkedHashMap<>();
                    fields.forEach(field -> row.put(field, tuple.get(field)));
                    return row;
                })
                .toList();
    }

    // LEFT JOIN each relation once, e.g. "group.groupName" and "group.groupId" share one join
    private Path<?> path(Root<Ledger> root, String entityPath, Map<String, From<?, ?>> joins) {
        String[] parts = entityPath.split("\\.");
        From<?, ?> from = root;
        for (int i = 0; i < parts.length - 1; i++) {
            From<?, ?> parent = from;
            String part = parts[i];
            from = joins.computeIfAbsent(String.join(".", Arrays.copyOf(parts, i + 1)),
                    key -> parent.join(part, JoinType.LEFT));
        }
        return from.get(parts[parts.length - 1]);
    }
}
