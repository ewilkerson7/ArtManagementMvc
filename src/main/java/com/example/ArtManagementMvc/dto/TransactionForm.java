package com.example.ArtManagementMvc.dto;
import com.example.ArtManagementMvc.model.Customer;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionForm {
    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(TransactionForm.class);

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
    private Customer customer= new Customer();

    @ManyToMany
    @JoinTable(
            name = "transaction_arts",
            joinColumns = @JoinColumn(name = "transaction_id"),
            inverseJoinColumns = @JoinColumn(name = "art_id")
    )
    private List<ArtForm> artPieces;
    private List<Integer> selectedArtIds = new ArrayList<>();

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
        if (StringUtils.isBlank(transactionId)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "transactionId cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.transactionId = transactionId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {

        if (customer == null) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "customer cannot be null."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.customer = customer;
    }

    public List<ArtForm> getArtPieces() {
        return artPieces;
    }

    public void setArtPieces(List<ArtForm> artPieces) {

        if (artPieces == null) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "artPieces cannot be null."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.artPieces = artPieces;
    }

    public List<Integer> getSelectedArtIds() {
        return selectedArtIds;
    }

    public void setSelectedArtIds(List<Integer> selectedArtIds) {
        if (selectedArtIds == null) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "selectedArtIds cannot be null."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.selectedArtIds = selectedArtIds;
    }

    public LocalDate getTransactionDate() {

        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {

/*        if (transactionDate == null) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "transactionDate cannot be null LocalDate."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }
*/
        this.transactionDate = transactionDate;
    }

    public Double getTransactionPrice() {
        return transactionPrice;
    }

    public void setTransactionPrice(Double transactionPrice) {

 //       if (transactionPrice > 0) {
            this.transactionPrice = transactionPrice;
 //       } else {
 //           IllegalArgumentException ex = new IllegalArgumentException("transactionPrice must be positive.");
 //           logger.error(ex.getMessage(), ex);
 //           throw ex;
  //      }


    }

}
