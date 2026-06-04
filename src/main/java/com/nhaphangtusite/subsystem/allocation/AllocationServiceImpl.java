package com.nhaphangtusite.subsystem.allocation;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nhaphangtusite.model.AllocationPlan;
import com.nhaphangtusite.model.AllocationPlanItem;
import com.nhaphangtusite.model.AllocationResult;
import com.nhaphangtusite.subsystem.allocation.repository.AllocationPlanRepository;
import com.nhaphangtusite.subsystem.allocation.service.AllocationService;
import com.nhaphangtusite.subsystem.allocation.service.OrderProposalService;
import com.nhaphangtusite.subsystem.allocation.service.SiteResponseService;
import com.nhaphangtusite.subsystem.order.IOrderRequestService;

@Service
public class AllocationServiceImpl implements IAllocationService {

    @Autowired private AllocationService allocationService;     
    @Autowired private OrderProposalService orderProposalService; 
    @Autowired private SiteResponseService siteResponseService; 
    @Autowired
    private AllocationPlanRepository allocationPlanRepository;
    @Autowired
    private IOrderRequestService orderRequestService;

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
    
    @Override
    @Transactional
    public void deleteProposedPlan(String requestId, String itemCode) {
        try {
            // HÀNH ĐỘNG 1: Xóa sạch dữ liệu phân bổ (Plan) đã chọn cho mặt hàng này dưới DB
            allocationPlanRepository.deleteByRequestIdAndMerchandiseCode(requestId, itemCode);
            
            // HÀNH ĐỘNG 2: Gọi dịch vụ Đơn hàng để cập nhật trạng thái đơn quay về trạng thái gốc
            orderRequestService.resetItemStatusToAllocating(requestId, itemCode);
            
            System.out.println("LOG: Thành công xóa Plan và reset trạng thái cho đơn " + requestId);
        } catch (Exception e) {
            System.err.println("Lỗi hệ thống khi thực hiện xóa và reset: " + e.getMessage());
            throw new RuntimeException("Thao tác thất bại: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<AllocationPlanItem> findSavedPlanItems(String requestId, String itemCode) {
        try {
            List<AllocationPlanItem> items = allocationPlanRepository.findByRequestIdAndMerchandiseCode(requestId, itemCode);
            return items != null ? items : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Lỗi khi truy vấn AllocationPlanItem từ DB: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}