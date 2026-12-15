package com.example.ArtManagementMvc.dto;

import io.micrometer.common.util.StringUtils;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class ArtForm {
    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(ArtForm.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 10, nullable = false, unique = true)
    @NotBlank(message = "Art Number is required")
    @Pattern(
            regexp = "^ART\\d{7}$",
            message = "Art_id must be 10 chars, starts with 'ART'."
    )
    private String artId;

    @Column(name = "art_type", insertable = false, updatable = false)
    private String artType;

    @Positive(message = "Price cannot be zero.")
    private double price;

    @Min(value = 1, message = "Year Created cannot be zero.")
    private int yearCreated;

    @NotBlank(message = "Title is required")
    private String title;

    @Column(length = 500)
    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Author Name is required")
    private String authorName;

    private boolean available = true;

    private double heightInches;
    private double widthInches;
    private String style;
    private String technique;
    private String category;
    private String openEditionType; // canvas, paper, or photo[cite: 1]
    private String material; // e.g., stone, metal, ceramic, wood, glass[cite: 1]
    private double weightOunces; // = 0.01f; //[cite: 1]


    // Getters and Setters omitted for brevity

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getArtId() {
        return artId;
    }

    public void setArtId(String artId) {
        if (StringUtils.isBlank(artId)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "artId cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }


        this.artId = artId;
    }

    public String getArtType() {
        return artType;
    }

    public void setArtType(String artType) {

        if (StringUtils.isBlank(artType)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "artType cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.artType = artType;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getYearCreated() {
        return yearCreated;
    }

    public void setYearCreated(int yearCreated) {

        if (yearCreated > 0) {
            this.yearCreated = yearCreated;
        } else {
            IllegalArgumentException ex = new IllegalArgumentException("yearCreated must be positive.");
            logger.error(ex.getMessage(), ex);
            throw ex;
        }


    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {

        if (StringUtils.isBlank(title)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "title cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (StringUtils.isBlank(description)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "description cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.description = description;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        if (StringUtils.isBlank(authorName)) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "authorName cannot be null, empty or only have white space."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        this.authorName = authorName;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }


    public double getHeightInches() {
        return heightInches;
    }

    public void setHeightInches(double heightInches) {
        this.heightInches = heightInches;
    }

    public double getWidthInches() {
        return widthInches;
    }

    public void setWidthInches(double widthInches) {
        this.widthInches = widthInches;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {

        this.style = style;
    }

    public String getTechnique() {
        return technique;
    }

    public void setTechnique(String technique) {
        this.technique = technique;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getOpenEditionType() { return openEditionType; }
    public void setOpenEditionType(String openEditionType) { this.openEditionType = openEditionType; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public double getWeightOunces() { return weightOunces; }
    public void setWeightOunces(double weightOunces) { this.weightOunces = weightOunces; }

}
