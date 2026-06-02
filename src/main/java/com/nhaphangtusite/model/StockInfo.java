package com.nhaphangtusite.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "stock_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "site_code", referencedColumnName = "siteCode")
    private Site site;  
    private String merchandiseCode;
    private double inStockQuantity;
    private String unit;
}