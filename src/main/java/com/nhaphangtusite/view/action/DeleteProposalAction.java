package com.nhaphangtusite.view.action;

import javax.swing.JOptionPane;
import com.nhaphangtusite.view.OrderDashboardFrame;
import com.nhaphangtusite.subsystem.allocation.IAllocationService;

public class DeleteProposalAction {

    private final OrderDashboardFrame dashboard;
    private final IAllocationService allocationService;

    public DeleteProposalAction(OrderDashboardFrame dashboard, IAllocationService allocationService) {
        this.dashboard = dashboard;
        this.allocationService = allocationService;
    }

    public void execute(int selectedRow) {
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(dashboard, 
                    "Vui lòng chọn một dòng mặt hàng trên bảng để tiến hành xóa đề xuất!", 
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Đọc dữ liệu trực tiếp từ TableModel của View nằm trong Dashboard
        String requestId = (String) dashboard.getView().tableModel.getValueAt(selectedRow, 0);
        String itemCode = (String) dashboard.getView().tableModel.getValueAt(selectedRow, 2);
        String status = (String) dashboard.getView().tableModel.getValueAt(selectedRow, 6);

        // RÀNG BUỘC CHẶN: Nếu đơn hàng đã được chốt/xác nhận phê duyệt
        if ("DA_XAC_NHAN".equals(status) || "COMPLETED".equals(status)) {
            JOptionPane.showMessageDialog(dashboard, 
                    "🔒 Đơn hàng đã được xác nhận phê duyệt, không thể xóa phương án!", 
                    "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!"DANG_CHO_PHAN_HOI".equals(status)) {
            JOptionPane.showMessageDialog(dashboard, 
                    "Mặt hàng này hiện tại không có đề xuất phân bổ nào để xóa!", 
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(dashboard, 
                "Bạn có chắc chắn muốn XÓA phương án đề xuất của đơn " + requestId + "?\nTrạng thái sẽ quay về 'ĐANG_PHAN_BO'.", 
                "Xác nhận xóa đề xuất", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Gọi xuống Subsystem để xóa dữ liệu phân bổ cũ
                allocationService.deleteProposedPlan(requestId, itemCode);
                
                JOptionPane.showMessageDialog(dashboard, "🗑️ Đã xóa phương án đề xuất thành công!");
                dashboard.refreshTableData(); // Làm mới lại bảng lưới
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dashboard, "Lỗi khi xóa phương án: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
