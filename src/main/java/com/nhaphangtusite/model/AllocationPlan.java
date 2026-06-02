package com.nhaphangtusite.model;

import java.util.List;

public class AllocationPlan {
    private final String planName;
    private final List<AllocationResult> details;
    private final double totalAllocated;
    private final boolean isFullySatisfied;

    public AllocationPlan(String planName, List<AllocationResult> details, double requiredQty) {
        this.planName = planName;
        this.details = details;
        this.totalAllocated = details.stream().mapToDouble(AllocationResult::getAllocatedQuantity).sum();
        this.isFullySatisfied = this.totalAllocated >= requiredQty;
    }

    public String getPlanName() { return planName; }
    public List<AllocationResult> getDetails() { return details; }
    public double getTotalAllocated() { return totalAllocated; }
    public boolean isFullySatisfied() { return isFullySatisfied; }
}
