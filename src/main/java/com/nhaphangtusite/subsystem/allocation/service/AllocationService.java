package com.nhaphangtusite.subsystem.allocation.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nhaphangtusite.model.AllocationPlan;
import com.nhaphangtusite.model.StockInfo;
import com.nhaphangtusite.repository.StockInfoRepository;

@Service
public class AllocationService {

    @Autowired
    private StockInfoRepository stockInfoRepository;

    @Autowired
    private DateTimeProvider dateTimeProvider;

    @Autowired
    private AllocationEngine allocationEngine;

    public List<AllocationPlan> calculateAllocationPlans(String itemCode, double requiredQty, Date desiredDate) {
        
        long daysAvailable = dateTimeProvider.calculateDaysAvailable(desiredDate);

        List<StockInfo> stocks = stockInfoRepository.findByMerchandiseCode(itemCode);

        List<AllocationPlan> plans = allocationEngine.generateAllPlans(stocks, daysAvailable, requiredQty);

        if (plans.isEmpty()) {
            throw new RuntimeException("Không tìm thấy phương án phân bổ khả thi nào đáp ứng thời gian quy định!");
        }

        return plans;
    }
}