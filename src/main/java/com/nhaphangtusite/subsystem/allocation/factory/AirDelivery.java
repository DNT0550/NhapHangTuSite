package com.nhaphangtusite.subsystem.allocation.factory;

import com.nhaphangtusite.model.Site;

public class AirDelivery implements DeliveryStrategy {
    @Override
    public String getMeansName() {
        return "air delivery";
    }

    @Override
    public int getDurationDays(Site site) {
        return site.getAirDays();
    }

    @Override
    public int getPriorityValue() {
        return 2;
    }
}
