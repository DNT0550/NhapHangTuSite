package com.nhaphangtusite.subsystem.allocation.factory;

import com.nhaphangtusite.model.Site;

public interface DeliveryStrategy {
    String getMeansName();      
    int getDurationDays(Site site); 
    int getPriorityValue();     
}