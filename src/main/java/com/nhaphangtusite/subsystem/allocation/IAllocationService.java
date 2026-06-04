package com.nhaphangtusite.subsystem.allocation;

import java.util.Date;
import java.util.List;

import com.nhaphangtusite.model.AllocationPlan;
import com.nhaphangtusite.model.AllocationPlanItem;
import com.nhaphangtusite.model.AllocationResult;

public interface IAllocationService {
    // 1. Tính toán ra 5 phương án phân bổ tối ưu/dự phòng
    List<AllocationPlan> calculateAllocationPlans(String itemCode, double requiredQty, Date desiredDate);
    
    // 2. Gửi đề xuất phương án được chọn và yêu cầu đổi trạng thái đơn hàng sang "DANG_CHO_PHAN_HOI"
    void submitProposedPlan(String requestId, String sku, String unit, List<AllocationResult> selectedDetails);
    
    // 3. Tiếp nhận phản hồi (Đồng ý/Từ chối) từ các kho vệ tinh
    void handleSiteFeedback(Long planItemId, boolean isAccepted);
    
    void deleteProposedPlan(String requestId, String itemCode);
    
    List<AllocationPlanItem> findSavedPlanItems(String requestId, String itemCode);
}