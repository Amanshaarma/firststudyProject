package com.tms.Main.Repository;

import com.tms.Main.Model.LrParty;
import com.tms.Main.Repository.CustomRepositoryImpl.LrPartyRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LrPartyRepository extends JpaRepository<LrParty, Long>, LrPartyRepositoryCustom {

    List<LrParty> findByCompanyIdOrderByPartyNameAsc(Long companyId);

    Optional<LrParty> findByIdAndCompanyId(Long id, Long companyId);

    // Same rule as uq_lr_parties_company_party. excludeId: null on create, own id on update
    @Query("""
            select count(p) > 0 from LrParty p
            where p.companyId = :companyId
              and lower(trim(p.partyName)) = lower(trim(:partyName))
              and (:excludeId is null or p.id <> :excludeId)
            """)
    boolean nameExists(@Param("companyId") Long companyId,
                       @Param("partyName") String partyName,
                       @Param("excludeId") Long excludeId);
}
