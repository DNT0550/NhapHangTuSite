package com.nhaphangtusite.subsystem.allocation.factory;

import java.util.HashMap;
import java.util.Map;

public class DeliveryFactory {
    private static final Map<String, DeliveryStrategy> strategies = new HashMap<>();

    static {
        strategies.put("SHIP", new ShipDelivery());
        strategies.put("AIR", new AirDelivery());
    }

    public static DeliveryStrategy getDeliveryMethod(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Phương thức vận chuyển không được để trống");
        }
        
        DeliveryStrategy strategy = strategies.get(type.toUpperCase().trim());
        if (strategy == null) {
            throw new IllegalArgumentException("Hệ thống chưa hỗ trợ phương thức vận chuyển: " + type);
        }
        return strategy;
    }
}