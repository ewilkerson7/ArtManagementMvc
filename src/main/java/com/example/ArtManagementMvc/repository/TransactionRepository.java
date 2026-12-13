package com.example.ArtManagementMvc.repository;
import com.example.ArtManagementMvc.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    boolean existsByTransactionIdIgnoreCase(String transactionId);

    List<Transaction> id(Integer id);
}
