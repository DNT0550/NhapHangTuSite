package com.nhaphangtusite.subsystem.allocation.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nhaphangtusite.model.AllocationPlanItem;
import com.nhaphangtusite.model.AllocationResult;
import com.nhaphangtusite.subsystem.allocation.repository.AllocationPlanRepository;
import com.nhaphangtusite.subsystem.order.IOrderRequestService;

@Service
public class OrderProposalService {

    @Autowired
    private AllocationPlanRepository allocationPlanRepository;

    @Autowired
    private IOrderRequestService orderRequestService;

    @Transactional
    public void submitProposedPlan(String requestId, String sku, String unit, List<AllocationResult> selectedDetails) {
    	orderRequestService.updateItemStatusToPendingResponse(requestId, sku);

        for (AllocationResult res : selectedDetails) {
            AllocationPlanItem planItem = new AllocationPlanItem();
            planItem.setRequestId(requestId);
            planItem.setMerchandiseCode(sku);
            planItem.setSiteCode(res.getSiteCode());
            planItem.setQuantity(res.getAllocatedQuantity());
            planItem.setUnit(unit);
            planItem.setDeliveryMeans(res.getDeliveryMeans());
            planItem.setApprovalStatus("CHO_XAC_NHAN");
            
            allocationPlanRepository.save(planItem);
        }
    }
}
