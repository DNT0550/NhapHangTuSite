package com.nhaphangtusite.subsystem.allocation.service;

import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class DateTimeProvider {

    public long calculateDaysAvailable(Date desiredDate) {
        if (desiredDate == null) {
            throw new IllegalArgumentException("Ngày mong muốn không được để trống.");
        }
        LocalDate today = LocalDate.now();
        LocalDate targetDate = desiredDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return ChronoUnit.DAYS.between(today, targetDate);
    }
}