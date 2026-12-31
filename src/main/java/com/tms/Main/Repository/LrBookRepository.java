package com.tms.Main.Repository;

import com.tms.Main.Model.LrBook;
import com.tms.Main.enumData.LrType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LrBookRepository extends JpaRepository<LrBook, Long>, LrBookRepositoryCustom {

    List<LrBook> findByTripTripId(Long tripId);

    List<LrBook> findByCompany_CompanyId(Long companyId);

    @Query("""
        select count(l) > 0 from LrBook l
        where l.company.companyId = :companyId
          and trim(l.lrNo) = :lrNo
          and l.lrType = :lrType
        """)
    boolean existsLrNo(@Param("companyId") Long companyId,
                       @Param("lrNo") String lrNo,
                       @Param("lrType") LrType lrType);

    Optional<LrBook> findByLrIdAndCompany_CompanyId(Long lrId, Long companyId);

    @Query("""
        select count(l) > 0 from LrBook l
        where l.company.companyId = :companyId
          and trim(l.lrNo) = :lrNo
          and l.lrType = :lrType
          and l.lrId <> :lrId
        """)
    boolean existsLrNoExcluding(@Param("companyId") Long companyId,
                                @Param("lrNo") String lrNo,
                                @Param("lrType") LrType lrType,
                                @Param("lrId") Long lrId);
}
