package com.nhaphangtusite.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "allocation_plans")
@Data                      
@NoArgsConstructor         
@AllArgsConstructor        
public class AllocationPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private String requestId;

    @Column(name = "merchandise_code", nullable = false)
    private String merchandiseCode;

    @Column(name = "site_code", nullable = false)
    private String siteCode;

    @Column(name = "quantity", nullable = false)
    private double quantity;

    @Column(name = "unit", nullable = false, length = 50)
    private String unit;

    @Column(name = "delivery_means", nullable = false)
    private String deliveryMeans;

    @Column(name = "approval_status", nullable = false)
    private String approvalStatus = "CHO_XAC_NHAN";

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
