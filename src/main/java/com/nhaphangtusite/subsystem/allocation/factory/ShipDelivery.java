package com.nhaphangtusite.subsystem.allocation.factory;

import com.nhaphangtusite.model.Site;

public class ShipDelivery implements DeliveryStrategy {
    @Override
    public String getMeansName() {
        return "ship delivery";
    }

    @Override
    public int getDurationDays(Site site) {
        return site.getShipDays();
    }

    @Override
    public int getPriorityValue() {
        return 1; 
    }
}