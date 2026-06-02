package com.nhaphangtusite.model;

import jakarta.persistence.*; 
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "order_request_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "request_id", nullable = false)
    @ToString.Exclude          
    @EqualsAndHashCode.Exclude 
    private OrderRequest orderRequest; 

    @Column(name = "merchandise_code", nullable = false)
    private String merchandiseCode; 

    @Column(name = "quantity_ordered", nullable = false)
    private double quantityOrdered; 

    @Column(name = "unit", nullable = false)
    private String unit; 

    @Column(name = "desired_year", nullable = false)
    private int desiredYear;

    @Column(name = "desired_month", nullable = false)
    private int desiredMonth;

    @Column(name = "desired_date", nullable = false)
    private int desiredDate;
    
    @Column(name = "status", nullable = false)
    private String status;
    
    public String getFormattedDesiredDate() {
        return String.format("%04d/%02d/%02d", desiredYear, desiredMonth, desiredDate);
    }
}