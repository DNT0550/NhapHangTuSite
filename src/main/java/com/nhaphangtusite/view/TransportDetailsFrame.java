package com.nhaphangtusite.view;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nhaphangtusite.model.AllocationResult;
import com.nhaphangtusite.subsystem.allocation.IAllocationService; // 💡 ĐÃ SỬA: Gọi qua Interface của Subsystem
import com.nhaphangtusite.view.component.TransportCalculator;
import com.nhaphangtusite.view.component.TransportDetailsView;

@Component
public class TransportDetailsFrame extends JFrame {

    @Autowired
    private NavigationController navigationController; // 💡 Ủy nhiệm điều hướng tập trung

    private final IAllocationService allocationService; // 💡 ĐÃ SỬA: Thay thế hoàn toàn lớp service nhỏ bằng Interface
    private final TransportDetailsView view = new TransportDetailsView();

    private String currentRequestId;
    private String currentItemCode;
    private String currentUnit;
    private List<AllocationResult> currentResults;

    @Autowired
    public TransportDetailsFrame(IAllocationService allocationService) {
        this.allocationService = allocationService;

        setTitle("Chi Tiết Phương Án Vận Tải Quốc Tế / Nội Địa");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(view); 

        // Đăng ký sự kiện thông qua bộ điều phối Mediator trung tâm
        view.btnBack.addActionListener(e -> 
        navigationController.navigateTo(this, "ALLOCATION_PROCESS", "BACK_ACTION")
        );
        view.btnApprove.addActionListener(e -> handleApproveProposal());
    }

    /**
     * Xử lý gửi phê duyệt đề xuất
     */
    private void handleApproveProposal() {
        int confirm = JOptionPane.showConfirmDialog(
                this, 
                "Bạn có chắc chắn muốn phát hành phương án đề xuất nhập hàng này tới các Site liên quan không?", 
                "Xác nhận gửi đề xuất", 
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            // 1. ✅ ĐÚNG KIẾN TRÚC: Gọi qua Interface tổng của phân hệ để thực hiện lưu trữ
            allocationService.submitProposedPlan(
                    currentRequestId, 
                    currentItemCode, 
                    currentUnit, 
                    currentResults
            );

            // 2. Thông báo thành công trực quan
            JOptionPane.showMessageDialog(this, 
                    "🚀 Gửi đề xuất thành công!\n" +
                    "Trạng thái mặt hàng " + currentItemCode + " đã chuyển sang 'ĐANG_CHO_PHAN_HOI'.\n" +
                    "Hệ thống đang đợi phản hồi duyệt từ các Site kho được chỉ định.",
                    "Thông báo kết quả", JOptionPane.INFORMATION_MESSAGE);
            
            // 3. Khóa nút đề xuất để chống Double Click
            view.btnApprove.setEnabled(false);
            
            // 4. 💡 ĐIỀU HƯỚNG VỀ DASHBOARD: Đẩy qua Mediator và yêu cầu làm mới dữ liệu lưới bảng
            navigationController.navigateTo(this, "ORDER_DASHBOARD", "REFRESH_DATA");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống khi gửi đề xuất: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    /**
     * Hàm nạp dữ liệu phân bổ từ màn hình thuật toán chuyển giao sang để hiển thị lên lưới vận tải
     */
    public void initTransportDetails(String requestId, String itemCode, double totalQty, String unit, List<AllocationResult> results) {
        this.currentRequestId = requestId;
        this.currentItemCode = itemCode;
        this.currentUnit = unit;
        this.currentResults = results;

        view.btnApprove.setEnabled(true);

        view.lblTitle.setText("Chi Tiết Phương Án Vận Tải - Mặt Hàng: " + itemCode);
        view.lblRouteInfo.setText("<html>Mặt hàng vận chuyển: <b>" + itemCode + "</b> (Mã đơn: " + requestId + ")<br>Tổng số lượng điều động: <font color='green'><b>" + totalQty + " " + unit + "</b></font></html>");
        view.lblTimeInfo.setText("<html>Hệ thống phân phối: Đã bóc tách thành <b>" + results.size() + " tuyến cung ứng độc lập</b> từ database.</html>");

        view.tableModel.setRowCount(0);

        for (AllocationResult res : results) {
            view.tableModel.addRow(new Object[]{
                res.getSiteCode(),
                itemCode,
                res.getAllocatedQuantity(),
                unit,
                TransportCalculator.getTransportIconWithText(res.getDeliveryMeans()),
                TransportCalculator.calculateEstimatedArrival(res.getDeliveryMeans())
            });
        }
    }
}