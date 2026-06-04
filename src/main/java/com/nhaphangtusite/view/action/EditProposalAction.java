package com.nhaphangtusite.view.action;

import javax.swing.JOptionPane;
import com.nhaphangtusite.view.OrderDashboardFrame;
import com.nhaphangtusite.view.NavigationController;
import com.nhaphangtusite.subsystem.allocation.IAllocationService;
import com.nhaphangtusite.model.OrderRequestItem;

public class EditProposalAction {

    private final OrderDashboardFrame dashboard;
    private final IAllocationService allocationService;
    private final NavigationController navigationController;

    public EditProposalAction(OrderDashboardFrame dashboard, IAllocationService allocationService, NavigationController navigationController) {
        this.dashboard = dashboard;
        this.allocationService = allocationService;
        this.navigationController = navigationController;
    }

    public void execute(int selectedRow) {
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(dashboard, 
                    "Vui lòng chọn một dòng mặt hàng trên bảng để tiến hành sửa đề xuất!", 
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String requestId = (String) dashboard.getView().tableModel.getValueAt(selectedRow, 0);
        String itemCode = (String) dashboard.getView().tableModel.getValueAt(selectedRow, 2);
        String status = (String) dashboard.getView().tableModel.getValueAt(selectedRow, 6);

        // RÀNG BUỘC CHẶN: Nếu đơn hàng đã được chốt/xác nhận phê duyệt
        if ("DA_XAC_NHAN".equals(status) || "COMPLETED".equals(status)) {
            JOptionPane.showMessageDialog(dashboard, 
                    "🔒 Đơn hàng đã được xác nhận phê duyệt, không thể chỉnh sửa phương án!", 
                    "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!"DANG_CHO_PHAN_HOI".equals(status)) {
            JOptionPane.showMessageDialog(dashboard, 
                    "Chỉ có thể sửa các mặt hàng đang ở trạng thái 'ĐANG_CHO_PHAN_HOI'!", 
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(dashboard, 
                "Hệ thống sẽ xóa phương án đề xuất cũ để chuyển sang trang phân bổ lại mới từ đầu.\nBạn có đồng ý không?", 
                "Xác nhận sửa đề xuất", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // 1. Thực hiện xóa phương án cũ dưới DB thông qua cổng Interface phân hệ
                allocationService.deleteProposedPlan(requestId, itemCode);
                
                // 2. Trích xuất thông tin dòng chọn chuyển dịch thành thực thể Entity ngữ cảnh
                OrderRequestItem contextItem = dashboard.getOrderRequestItemFromRow(selectedRow);
                
                // 3. Ủy nhiệm cho bộ điều phối chuyển hướng người dùng sang trang xử lý thuật toán phân bổ
                navigationController.navigateTo(dashboard, "ALLOCATION_PROCESS", contextItem);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dashboard, "Lỗi khi khởi tạo luồng sửa: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
