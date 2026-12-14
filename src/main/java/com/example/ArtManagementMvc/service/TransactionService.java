package com.example.ArtManagementMvc.service;

import com.example.ArtManagementMvc.exception.DuplicateObjectException;
import com.example.ArtManagementMvc.exception.InvalidTransOperationException;
import com.example.ArtManagementMvc.exception.InvalidTransactionException;
import com.example.ArtManagementMvc.model.Art;
import com.example.ArtManagementMvc.model.Painting;
import com.example.ArtManagementMvc.model.Sculpture;
import com.example.ArtManagementMvc.model.Transaction;
import com.example.ArtManagementMvc.repository.ArtRepository;
import com.example.ArtManagementMvc.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepo;
    private final ArtRepository artRepo;

    public TransactionService(TransactionRepository transactionRepo, ArtRepository artRepo) {
        this.transactionRepo = transactionRepo;
        this.artRepo = artRepo;
    }

    public List<Transaction> findAllTransactions() {
        return transactionRepo.findAll();
    }

    public Optional<Transaction> findTransactionById(int id) {
        return Optional.of(transactionRepo.findById(id)
                .orElseThrow(() -> {
                    IllegalArgumentException ex = new IllegalArgumentException(
                            "Invalid transaction ID: " + id
                    );
                    logger.error(ex.getMessage(), ex);
                    return ex;
                }));
    }

    // --- TRANSACTION CRUD ---
    @Transactional
    public Transaction addTransaction(Transaction transaction) {
        if (transaction.getId() != null && transactionRepo.existsById(transaction.getId())) {
            DuplicateObjectException ex = new DuplicateObjectException(
                    "Transaction already exists on add action with the same id: " + transaction.getId()
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        if (transactionRepo.existsByTransactionIdIgnoreCase(transaction.getTransactionId())) {
            DuplicateObjectException ex = new DuplicateObjectException(
                    "Transaction id already exists: " + transaction.getTransactionId()
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        try {
            return transactionRepo.save(transaction);
        } catch (Exception e) {
            String error = "addTransaction Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    @Transactional
    public Transaction updateTransaction(Transaction transaction) {
        if (transaction.getId() != null && !transactionRepo.existsById(transaction.getId())) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "Transaction not found for update."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        try {

            Transaction t = transactionRepo.save(transaction);

            if(transaction.getTransactionDate() != null)
                t = completeTransaction(transaction.getId());

            return t;
        } catch (Exception e) {
            String error = "updateTransaction Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    @Transactional
    public void deleteTransaction(int id) {
        try {
            transactionRepo.deleteById(id);
        } catch (Exception e) {
            String error = "deleteTransaction Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    public double calculateTransactionPrice(Transaction transaction) {
        double total = 0.0;
        for (Art art : transaction.getArtPieces()) {
            total += art.getPrice();
            total += 10.99; // Basic shipping cost per piece[cite: 1]

            if (art instanceof Sculpture) {
                total += ((Sculpture) art).getWeightOunces() * 0.20; // Sculpture additional cost[cite: 1]
            } else if (art instanceof Painting) {
                Painting p = (Painting) art;
                double area = p.getHeightInches() * p.getWidthInches();
                if (area < 100) {
                    total += 5.99; // Less than 100 sq inches[cite: 1]
                } else if (area <= 300) {
                    total += 10.99; // Between 100 and 300 sq inches[cite: 1]
                } else {
                    total += 15.99; // Above 300 sq inches[cite: 1]
                }
            }
        }
        return total;
    }

    public Transaction completeTransaction(int id) {
        Transaction t = transactionRepo.findById(id)
                .orElseThrow(() -> {
                    InvalidTransOperationException ex = new InvalidTransOperationException("Transaction not found on complete");
                    logger.error(ex.getMessage(), ex);
                    return ex;
                });

        if (t.getTransactionDate() != null) {
            InvalidTransactionException ex = new InvalidTransactionException("Transaction is already completed.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        // Verify all art pieces are still available
        for (Art art : t.getArtPieces()) {
            if (!artRepo.existsById(art.getId())) {
                InvalidTransactionException ex = new InvalidTransactionException("Art work " + art.getId() + " is no longer in available list.");
                logger.error(ex.getMessage(), ex);
                throw ex;
            }
        }

        t.setTransactionPrice(calculateTransactionPrice(t));
        t.setTransactionDate(LocalDate.now()); // Sets date and signifies completion[cite: 1]

        // Remove art from inventory upon completion
        artRepo.deleteAll(t.getArtPieces()); //[cite: 1]

        return transactionRepo.save(t);
    }
}