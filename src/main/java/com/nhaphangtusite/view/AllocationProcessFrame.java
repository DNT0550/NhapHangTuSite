package com.nhaphangtusite.view;

import java.awt.Color;
import java.util.Date;
import java.util.List;

import javax.swing.Box;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nhaphangtusite.model.AllocationPlan;
import com.nhaphangtusite.subsystem.allocation.IAllocationService; // 💡 ĐÃ SỬA: Gọi qua Interface
import com.nhaphangtusite.view.component.AllocationFormatter;
import com.nhaphangtusite.view.component.AllocationProcessView;
import com.nhaphangtusite.view.component.SiteAllocationCard;

@Component
public class AllocationProcessFrame extends JFrame {

    @Autowired
    private NavigationController navigationController; // 💡 Ủy nhiệm điều hướng tập trung

    private final IAllocationService allocationService; // 💡 Dùng Interface thay vì Class thực thi cụ thể
    private final AllocationProcessView view = new AllocationProcessView();

    private List<AllocationPlan> availablePlans;
    private int currentPlanIndex = 0;

    // Ngữ cảnh nghiệp vụ của dòng đơn hàng đang xử lý
    private String currentRequestId;
    private String currentItemCode;
    private double currentRequiredQty;
    private String currentUnit;

    @Autowired
    public AllocationProcessFrame(IAllocationService allocationService) {
        this.allocationService = allocationService;

        setTitle("Xử Lý Thuật Toán Phán Bổ Cung Ứng Quốc Tế");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setContentPane(view);
        setLocationRelativeTo(null);

        // Đăng ký sự kiện thông qua Bộ điều phối trung tâm
        view.btnBack.addActionListener(e -> navigationController.navigateTo(this, "ORDER_DASHBOARD", null));
        view.btnSubmit.addActionListener(e -> handleSubmitAction());
        view.btnPrevPlan.addActionListener(e -> switchPlan(-1));
        view.btnNextPlan.addActionListener(e -> switchPlan(1));
    }

    /**
     * Tiếp nhận dữ liệu từ bộ điều hướng và kích hoạt tính toán thuật toán
     */
    public void initAllocationData(String requestId, String merchandiseCode, double requiredQty, String unit, Date desiredDate) {
        this.currentRequestId = requestId;
        this.currentItemCode = merchandiseCode;
        this.currentRequiredQty = requiredQty;
        this.currentUnit = unit;
        this.currentPlanIndex = 0;

        view.lblTitle.setText("Xử lý Phân bổ Đơn hàng (" + merchandiseCode + ")");

        try {
            // Tính toán đa phương án thông qua cổng Subsystem
            this.availablePlans = allocationService.calculateAllocationPlans(merchandiseCode, requiredQty, desiredDate);
            renderCurrentPlan();
        } catch (Exception ex) {
            handleFailureView(requiredQty, ex.getMessage());
        }
    }

    /**
     * Vẽ lại giao diện tương ứng với Phương án đang chọn
     */
    private void renderCurrentPlan() {
        AllocationPlan activePlan = availablePlans.get(currentPlanIndex);
        
        // 1. Cập nhật thanh điều hướng
        view.btnPrevPlan.setEnabled(currentPlanIndex > 0);
        view.btnNextPlan.setEnabled(currentPlanIndex < availablePlans.size() - 1);
        view.lblPlanTitle.setText("Hiển thị: " + activePlan.getPlanName() + " (Số " + (currentPlanIndex + 1) + "/" + availablePlans.size() + ")");

        // 2. Nạp các danh sách kho vệ tinh động
        view.panelSitesContainer.removeAll();
        for (var res : activePlan.getDetails()) {
            view.panelSitesContainer.add(new SiteAllocationCard(res));
            view.panelSitesContainer.add(Box.createVerticalStrut(10));
        }

        // 3. Đổ dữ liệu thống kê tổng hợp phương án sang panel phải
        view.lblTotalRequired.setText(currentRequiredQty + " " + currentUnit);
        view.lblTotalAllocated.setText(activePlan.getTotalAllocated() + " " + currentUnit);
        view.lblProgressStatus.setText(AllocationFormatter.getStatusText(activePlan.getTotalAllocated(), currentRequiredQty));
        view.lblProgressStatus.setForeground(AllocationFormatter.getStatusColor(activePlan.getTotalAllocated(), currentRequiredQty));
        view.lblSuggText.setText(AllocationFormatter.buildSuggestionHtml(activePlan.getDetails(), currentRequiredQty, activePlan.getTotalAllocated()));

        view.panelSitesContainer.revalidate();
        view.panelSitesContainer.repaint();
    }

    private void switchPlan(int direction) {
        if (availablePlans == null || availablePlans.isEmpty()) return;
        int targetIndex = currentPlanIndex + direction;
        if (targetIndex >= 0 && targetIndex < availablePlans.size()) {
            currentPlanIndex = targetIndex;
            renderCurrentPlan();
        }
    }

    private void handleSubmitAction() {
        if (availablePlans == null || availablePlans.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy phương án phân bổ khả thi để tiếp tục!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String confirmMessage = "Bạn có chắc chắn muốn phát hành phương án đề xuất nhập hàng này tới các Site liên quan không?";

        int confirm = JOptionPane.showConfirmDialog(this, confirmMessage, "Xác nhận gửi đề xuất", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            // 1. Lấy đúng phương án đang chọn trên giao diện
            AllocationPlan chosenPlan = availablePlans.get(currentPlanIndex);

            // 2. Lấy trực tiếp danh sách kết quả thuật toán List<AllocationResult> từ phương án
            List<com.nhaphangtusite.model.AllocationResult> results = chosenPlan.getDetails();

            allocationService.submitProposedPlan(this.currentRequestId, this.currentItemCode, this.currentUnit, results);
            JOptionPane.showMessageDialog(this, "🚀 Gửi đề xuất phân bổ thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            
            // 4. ĐIỀU HƯỚNG VỀ DASHBOARD và làm mới bảng dữ liệu
            navigationController.navigateTo(this, "ORDER_DASHBOARD", "REFRESH_DATA");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống khi xử lý đề xuất: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void handleFailureView(double required, String errMsg) {
        view.lblTotalRequired.setText(required + " " + currentUnit);
        view.lblTotalAllocated.setText("0 " + currentUnit);
        view.lblProgressStatus.setText("THẤT BẠI");
        view.lblProgressStatus.setForeground(Color.RED);
        view.lblSuggText.setText("<html><font color='red'><b>Lỗi hệ thống:</b> " + errMsg + "</font></html>");
        view.btnPrevPlan.setEnabled(false);
        view.btnNextPlan.setEnabled(false);
        view.lblPlanTitle.setText("Không có phương án khả thi");
        view.panelSitesContainer.removeAll();
        view.panelSitesContainer.revalidate();
        view.panelSitesContainer.repaint();
    }
}