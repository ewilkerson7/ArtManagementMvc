package com.example.ArtManagementMvc.repository;
import com.example.ArtManagementMvc.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    boolean existsByTransactionIdIgnoreCase(String transactionId);

    List<Transaction> id(Integer id);

//    @Query(value = "SELECT transaction_date FROM transaction WHERE id = :id", nativeQuery = true)
//    LocalDate findTransactionDateById(@Param("id") Integer id);

    @org.springframework.transaction.annotation.Transactional(
            propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW,
            readOnly = true
    )
    @Query("SELECT t.transactionDate FROM Transaction t WHERE t.id = :id")
    LocalDate findTransactionDateById(@Param("id") Integer id);
}
