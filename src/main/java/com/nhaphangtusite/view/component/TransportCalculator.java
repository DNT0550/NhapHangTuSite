package com.nhaphangtusite.view.component;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class TransportCalculator {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy/MM/dd");

    public static String getTransportIconWithText(String deliveryMeans) {
        String icon = "air delivery".equalsIgnoreCase(deliveryMeans) ? "✈️ " : "🚢 ";
        return icon + deliveryMeans.toUpperCase();
    }

    public static String calculateEstimatedArrival(String deliveryMeans) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        
        int daysToAdd = "air delivery".equalsIgnoreCase(deliveryMeans) ? 3 : 15;
        cal.add(Calendar.DAY_OF_YEAR, daysToAdd);
        
        return SDF.format(cal.getTime());
    }
}