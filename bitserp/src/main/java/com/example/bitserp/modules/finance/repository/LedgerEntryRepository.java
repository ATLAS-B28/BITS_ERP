package com.example.bitserp.modules.finance.repository;

import com.example.bitserp.modules.finance.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Integer> {
    List<LedgerEntry> findByType(String type);
    List<LedgerEntry> findByReferenceTypeAndReferenceId(String referenceType, UUID referenceId);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM LedgerEntry e" +
            " WHERE e.type = 'DEBIT'")
    BigDecimal findTotalDebits();

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM LedgerEntry e WHERE " +
            "e.type = 'CREDIT'")
    BigDecimal findTotalCredits();

    @Query("SELECT COALESCE(SUM(e.amount),0) FROM LedgerEntry e WHERE e.account = :account " +
            "AND e.createdAt >= :from AND e.createdAt < :to")
    BigDecimal sumByAccount(@Param("account") String account,
                            @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);
    @Query("SELECT COALESCE(SUM(e.amount),0) FROM LedgerEntry e WHERE e.type = :type " +
            "AND e.createdAt >= :from AND e.createdAt < :to")
    BigDecimal sumByType(@Param("type") String type,
                         @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

}
