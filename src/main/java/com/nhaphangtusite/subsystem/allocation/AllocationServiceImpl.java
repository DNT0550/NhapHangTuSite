package com.nhaphangtusite.subsystem.allocation;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nhaphangtusite.model.AllocationPlan;
import com.nhaphangtusite.model.AllocationResult;
import com.nhaphangtusite.subsystem.allocation.service.AllocationService;
import com.nhaphangtusite.subsystem.allocation.service.OrderProposalService;
import com.nhaphangtusite.subsystem.allocation.service.SiteResponseService;

@Service
public class AllocationServiceImpl implements IAllocationService {

    @Autowired private AllocationService allocationService;     
    @Autowired private OrderProposalService orderProposalService; 
    @Autowired private SiteResponseService siteResponseService;   

    @Override
    public List<AllocationPlan> calculateAllocationPlans(String itemCode, double requiredQty, Date desiredDate) {
        return allocationService.calculateAllocationPlans(itemCode, requiredQty, desiredDate);
    }

    @Override
    public void submitProposedPlan(String requestId, String sku, String unit, List<AllocationResult> selectedDetails) {
        orderProposalService.submitProposedPlan(requestId, sku, unit, selectedDetails);
    }

    @Override
    public void handleSiteFeedback(Long planItemId, boolean isAccepted) {
        siteResponseService.handleSiteFeedback(planItemId, isAccepted);
    }
}