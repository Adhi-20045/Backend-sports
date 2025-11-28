package com.slms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

@Entity
@Table(name = "ticket_categories")
public class TicketCategory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    private Match match;
    
    @NotBlank
    @Column(name = "category_name")
    private String categoryName; // VIP, Premium, Standard, General
    
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;
    
    @Column(name = "quantity_available")
    private Integer quantityAvailable;
    
    @Column(name = "quantity_sold")
    private Integer quantitySold = 0;
    
    private String description;
    
    // Constructors
    public TicketCategory() {}
    
    public TicketCategory(Match match, String categoryName, BigDecimal price, Integer quantityAvailable) {
        this.match = match;
        this.categoryName = categoryName;
        this.price = price;
        this.quantityAvailable = quantityAvailable;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Match getMatch() { return match; }
    public void setMatch(Match match) { this.match = match; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public Integer getQuantityAvailable() { return quantityAvailable; }
    public void setQuantityAvailable(Integer quantityAvailable) { this.quantityAvailable = quantityAvailable; }
    
    public Integer getQuantitySold() { return quantitySold; }
    public void setQuantitySold(Integer quantitySold) { this.quantitySold = quantitySold; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    // Helper method
    public Integer getQuantityRemaining() {
        return quantityAvailable - quantitySold;
    }
}