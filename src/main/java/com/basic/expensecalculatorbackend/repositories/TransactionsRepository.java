package com.basic.expensecalculatorbackend.repositories;

import com.basic.expensecalculatorbackend.data.enums.TransactionTypeEnum;
import com.basic.expensecalculatorbackend.data.model.entities.TransactionsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionsRepository extends JpaRepository<TransactionsEntity, Long> {
    List<TransactionsEntity> findByCycleId(Long id);

    @Query("""
                           Select t from TransactionsEntity t
                           Where t.cycle.id = :cycleId
                           And (:type is NULL OR t.type =:type)
                           And (:category is NULL OR LOWER(t.category) =LOWER(:category))
                           AND (:startDate is NULL OR t.date >= :startDate)
                           AND (:endDate is NULL OR t.date <= :endDate)
                           AND (:search is NULL OR (
                                        LOWER(t.merchant) LIKE LOWER(CONCAT('%', :search, '%')) OR
                                        LOWER(t.category) LIKE LOWER(CONCAT('%', :search, '%')) OR
                                        LOWER(t.note) LIKE LOWER(CONCAT('%', :search, '%'))
                           ))
                           ORDER BY t.date DESC, t.time DESC
            """
    )
    List<TransactionsEntity> findByFilters(@Param("cycleId")Long cycleId,
                                           @Param("type") TransactionTypeEnum type,
                                           @Param("category") String category,
                                           @Param("startDate") java.time.LocalDate startDate,
                                           @Param("endDate") java.time.LocalDate endDate,
                                           @Param("search") String search);

}
