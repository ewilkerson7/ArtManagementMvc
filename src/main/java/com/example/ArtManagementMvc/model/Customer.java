package com.example.ArtManagementMvc.model;
import com.example.ArtManagementMvc.dto.TransactionForm;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Embeddable
public class Customer {
    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(TransactionForm.class);

    @NotBlank(message = "firstName is required")
    private String firstName;

    @NotBlank(message = "lastName is required")
    private String lastName;

    @NotBlank(message = "mailingAddress is required")
    private String mailingAddress;

    @NotBlank(message = "phoneNumber is required")
    @Pattern(regexp = "^\\(?([0-9]{3})\\)?[-.\\s]?([0-9]{3})[-.\\s]?([0-9]{4})$", message = "Phone number must be 123-456-7890, (123) 456-7890, 123.456.7890, or 1234567890")
    private String phoneNumber;

    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email address")
    private String email;

    // Getters and Setters


    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (StringUtils.isBlank(firstName)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "firstName cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (StringUtils.isBlank(lastName)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "lastName cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.lastName = lastName;
    }

    public String getMailingAddress() {
        return mailingAddress;
    }

    public void setMailingAddress(String mailingAddress) {
        if (StringUtils.isBlank(mailingAddress)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "mailingAddress cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.mailingAddress = mailingAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (StringUtils.isBlank(phoneNumber)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "phoneNumber cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (StringUtils.isBlank(email)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "email cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.email = email;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}