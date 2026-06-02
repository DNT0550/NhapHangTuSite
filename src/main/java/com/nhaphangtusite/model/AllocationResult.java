package com.nhaphangtusite.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AllocationResult {
    private String siteCode;
    private double allocatedQuantity;
    private String deliveryMeans; 
}
