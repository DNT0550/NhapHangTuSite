package com.nhaphangtusite.view;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nhaphangtusite.model.AllocationResult;
import com.nhaphangtusite.subsystem.allocation.IAllocationService;
import com.nhaphangtusite.view.component.TransportCalculator;
import com.nhaphangtusite.view.component.TransportDetailsView;

@Component
public class TransportDetailsFrame extends JFrame {

    @Autowired
    private NavigationController navigationController; // Ủy nhiệm điều hướng tập trung

    private final IAllocationService allocationService; 
    private final TransportDetailsView view = new TransportDetailsView();

    private String currentRequestId;
    private String currentItemCode;
    private String currentUnit;
    private List<AllocationResult> currentResults;

    @Autowired
    public TransportDetailsFrame(IAllocationService allocationService) {
        this.allocationService = allocationService;

        setTitle("Chi Tiết Phương Án Vận Tải Quốc Tế / Nội Địa (Chế độ xem)");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(view); 

        // 🚀 ĐÃ CẬP NHẬT: Đăng ký sự kiện thông qua bộ điều phối Mediator để quay thẳng về Dashboard
        view.btnBackToDashboard.addActionListener(e -> 
            navigationController.navigateTo(this, "ORDER_DASHBOARD", "REFRESH_DATA")
        );
        
        // 💡 Lưu ý: Nếu muốn viết thêm logic cho nút In Ấn (btnPrint), bạn có thể bổ sung tại đây:
        view.btnPrint.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "🖨️ Chức năng kết nối máy in đang được thực thi...", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    /**
     * Hàm nạp dữ liệu phân bổ từ màn hình thuật toán chuyển giao sang để hiển thị lên lưới vận tải
     */
    public void initTransportDetails(String requestId, String itemCode, double totalQty, String unit, List<AllocationResult> results) {
        this.currentRequestId = requestId;
        this.currentItemCode = itemCode;
        this.currentUnit = unit;
        this.currentResults = results;

        // 💡 ĐÃ XÓA: Dòng lệnh setEnabled cho nút btnApprove cũ để tránh lỗi biên dịch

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