package com.tms.Main.Repository.CustomRepositoryImpl;

import com.tms.Main.Model.LrParty;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface LrPartyRepositoryCustom {

    // fields must already be validated entity property names, without duplicates
    List<Map<String, Object>> findFieldsByCompanyId(Long companyId, List<String> fields);

    Optional<Map<String, Object>> findFieldsByIdAndCompanyId(Long id, Long companyId, List<String> fields);

    class LrPartyRepositoryCustomImpl implements LrPartyRepositoryCustom {

        @PersistenceContext
        private EntityManager entityManager;

        @Override
        public List<Map<String, Object>> findFieldsByCompanyId(Long companyId, List<String> fields) {
            return selectFields(null, companyId, fields);
        }

        @Override
        public Optional<Map<String, Object>> findFieldsByIdAndCompanyId(Long id, Long companyId,
                                                                        List<String> fields) {
            return selectFields(id, companyId, fields).stream().findFirst();
        }

        // id == null returns all of the company's parties
        private List<Map<String, Object>> selectFields(Long id, Long companyId, List<String> fields) {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Tuple> query = cb.createTupleQuery();
            Root<LrParty> party = query.from(LrParty.class);

            List<Selection<?>> selections = fields.stream()
                    .<Selection<?>>map(field -> party.get(field).alias(field))
                    .toList();

            Predicate filter = cb.equal(party.get("companyId"), companyId);
            if (id != null) {
                filter = cb.and(filter, cb.equal(party.get("id"), id));
            }

            query.select(cb.tuple(selections.toArray(Selection<?>[]::new)))
                    .where(filter)
                    .orderBy(cb.asc(party.get("partyName")), cb.asc(party.get("id")));

            return entityManager.createQuery(query).getResultStream()
                    .map(tuple -> {
                        Map<String, Object> row = new LinkedHashMap<>();
                        fields.forEach(field -> row.put(field, tuple.get(field)));
                        return row;
                    })
                    .toList();
        }
    }
}
