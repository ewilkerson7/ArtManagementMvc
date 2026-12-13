package com.example.ArtManagementMvc.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

@Entity
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 8, nullable = false, unique = true)
    @NotBlank(message = "Transaction Id is required")
    @Pattern(
            regexp = "^TXN-\\d{4}$",
            message = "transactionId must be 8 chars, starts with 'TXN-'."
    )
    private String transactionId;

    @Embedded
    private Customer customer;

    @ManyToMany
    @JoinTable(
            name = "transaction_arts",
            joinColumns = @JoinColumn(name = "transaction_id"),
            inverseJoinColumns = @JoinColumn(name = "art_id")
    )
    private List<Art> artPieces;

    private LocalDate transactionDate; // Null means incomplete
    private Double transactionPrice;

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<Art> getArtPieces() {
        return artPieces;
    }

    public void setArtPieces(List<Art> artPieces) {
        this.artPieces = artPieces;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Double getTransactionPrice() {
        return transactionPrice;
    }

    public void setTransactionPrice(Double transactionPrice) {
        this.transactionPrice = transactionPrice;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
