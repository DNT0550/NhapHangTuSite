package com.nhaphangtusite.subsystem.allocation.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nhaphangtusite.model.AllocationPlanItem;
import com.nhaphangtusite.subsystem.allocation.repository.AllocationPlanRepository;
import com.nhaphangtusite.subsystem.order.IOrderRequestService;

@Service
public class SiteResponseService {

    @Autowired
    private AllocationPlanRepository allocationPlanRepository;

    @Autowired
    private IOrderRequestService orderRequestService;

    @Transactional
    public void handleSiteFeedback(Long planItemId, boolean isAccepted) {
        AllocationPlanItem planItem = allocationPlanRepository.findById(planItemId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bản ghi phân bổ với ID: " + planItemId));

        planItem.setApprovalStatus(isAccepted ? "DA_CHAP_NHAN" : "TU_CHOI");
        allocationPlanRepository.save(planItem);

        checkAndFinalizeOrderState(planItem.getRequestId(), planItem.getMerchandiseCode());
    }

    private void checkAndFinalizeOrderState(String requestId, String sku) {
        long remainingUnapproved = allocationPlanRepository.countUnapprovedItems(requestId, sku);

        if (remainingUnapproved == 0) {
        	orderRequestService.finalizeOrderStateToSuccess(requestId, sku);
        }
    }
}