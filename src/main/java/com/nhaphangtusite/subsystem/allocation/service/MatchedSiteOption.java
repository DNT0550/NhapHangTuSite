package com.nhaphangtusite.subsystem.allocation.service;

public class MatchedSiteOption implements Comparable<MatchedSiteOption> {
    private final String siteCode;
    private final double inStockQty;
    private final String deliveryMeans;
    private final int priorityGroup;

    public MatchedSiteOption(String siteCode, double inStockQty, String deliveryMeans, int priorityGroup) {
        this.siteCode = siteCode;
        this.inStockQty = inStockQty;
        this.deliveryMeans = deliveryMeans;
        this.priorityGroup = priorityGroup;
    }

    public String getSiteCode() { return siteCode; }
    public double getInStockQty() { return inStockQty; }
    public String getDeliveryMeans() { return deliveryMeans; }
    public int getPriorityGroup() { return priorityGroup; }

    @Override
    public int compareTo(MatchedSiteOption other) {
        if (this.priorityGroup != other.priorityGroup) {
            return Integer.compare(this.priorityGroup, other.priorityGroup);
        }
        return Double.compare(other.inStockQty, this.inStockQty);
    }
}
