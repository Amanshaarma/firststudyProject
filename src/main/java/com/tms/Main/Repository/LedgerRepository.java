package com.tms.Main.Repository;

import com.tms.Main.Model.Ledger;
import com.tms.Main.Repository.CustomRepositoryImpl.LedgerRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LedgerRepository extends JpaRepository<Ledger, Long>, LedgerRepositoryCustom {

    Optional<Ledger> findByLedgerIdAndCompanyId(Long ledgerId, Long companyId);

    boolean existsByCompanyIdAndLedgerNameIgnoreCase(Long companyId, String ledgerName);

    boolean existsByCompanyIdAndLedgerNameIgnoreCaseAndLedgerIdNot(Long companyId, String ledgerName, Long ledgerId);
}
