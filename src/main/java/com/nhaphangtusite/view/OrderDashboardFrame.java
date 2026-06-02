package com.nhaphangtusite.view;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nhaphangtusite.model.OrderRequest;
import com.nhaphangtusite.model.OrderRequestItem;
import com.nhaphangtusite.subsystem.order.IOrderRequestService;
import com.nhaphangtusite.view.component.OrderDashboardView;

@Component
public class OrderDashboardFrame extends JFrame {

    @Autowired
    private NavigationController navigationController; 

    private final IOrderRequestService orderRequestService;
    private final OrderDashboardView view = new OrderDashboardView(); 

    @Autowired
    public OrderDashboardFrame(IOrderRequestService orderRequestService) {
        this.orderRequestService = orderRequestService;

        setTitle("Logistics Pro - Hệ Thống Quản Lý Đặt Hàng");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(view); 

        // Đăng ký sự kiện điều hướng màn hình khi bấm nút Phân bổ
        view.btnGoToAllocate.addActionListener(e -> handleAllocateNavigation());
        
        // Tự động nạp dữ liệu lên bảng khi ứng dụng khởi chạy
        loadRealDataToTable();
    }

    /**
     * Bộ điều khiển hành động: Thu thập dữ liệu từ dòng chọn và đóng gói sang Object ngữ cảnh
     */
    private void handleAllocateNavigation() {
        int selectedRow = view.tblRequests.getSelectedRow();
        
        // Kiểm tra an toàn xem người dùng đã chọn dòng nào chưa
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                    "Vui lòng chọn một dòng mặt hàng trên bảng danh sách để tiến hành phân bổ!", 
                    "Thông báo chưa chọn hàng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // 1. KHỞI TẠO ĐỐI TƯỢNG NGỮ CẢNH KHỚP TOÀN VẸN CẤU TRÚC ENTITY CỦA BẠN
            OrderRequestItem contextItem = new OrderRequestItem();
            
            // Xử lý quan hệ: Tạo đối tượng OrderRequest giả lập để bọc requestId
            OrderRequest mockOrder = new OrderRequest();
            mockOrder.setRequestId(view.tableModel.getValueAt(selectedRow, 0).toString()); // Cột 0: Mã Yêu Cầu
            contextItem.setOrderRequest(mockOrder); 

            contextItem.setMerchandiseCode(view.tableModel.getValueAt(selectedRow, 2).toString()); // Cột 2: Mã Hàng
            contextItem.setQuantityOrdered(Double.parseDouble(view.tableModel.getValueAt(selectedRow, 3).toString())); // Cột 3: Số Lượng
            contextItem.setUnit(view.tableModel.getValueAt(selectedRow, 4).toString()); // Cột 4: Đơn Vị Tính
            contextItem.setStatus(view.tableModel.getValueAt(selectedRow, 6).toString()); // Cột 6: Trạng Thái

            // Trích xuất chuỗi định dạng "yyyy/MM/dd" (Cột 5) và cắt thành 3 phần số nguyên độc lập
            String dateStr = view.tableModel.getValueAt(selectedRow, 5).toString(); 
            String[] dateParts = dateStr.split("/"); 
            
            contextItem.setDesiredYear(Integer.parseInt(dateParts[0]));
            contextItem.setDesiredMonth(Integer.parseInt(dateParts[1]));
            contextItem.setDesiredDate(Integer.parseInt(dateParts[2]));

            // 2. ỦY NHIỆM CHO MEDIATOR ĐIỀU HƯỚNG SANG MÀN HÌNH THUẬT TOÁN PHÂN BỔ
            navigationController.navigateTo(this, "ALLOCATION_PROCESS", contextItem);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi phân tích dữ liệu dòng chọn: " + ex.getMessage(), 
                    "Lỗi xử lý hệ thống", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    /**
     * Nạp dữ liệu từ database: Sử dụng cổng giao tiếp Interface kẹo mút
     */
    private void loadRealDataToTable() {
        try {
            view.tableModel.setRowCount(0); // Làm sạch bảng
            
            List<OrderRequest> realRequests = orderRequestService.getAllOrderRequests();

            for (OrderRequest req : realRequests) {
                if (req.getItems() == null) continue;
                
                for (OrderRequestItem item : req.getItems()) {
                    // Đổ dữ liệu phẳng ra bảng lưới Grid để hiển thị
                    view.tableModel.addRow(new Object[]{
                        req.getRequestId(),             // Cột 0
                        req.getSendingDepartment(),     // Cột 1
                        item.getMerchandiseCode(),      // Cột 2
                        item.getQuantityOrdered(),      // Cột 3
                        item.getUnit(),                 // Cột 4
                        item.getFormattedDesiredDate(), // Cột 5 (Chuỗi yyyy/MM/dd sinh tự động từ hàm của bạn)
                        item.getStatus()                // Cột 6
                    });
                }
            }
        } catch (Exception ex) {
            System.err.println("Lỗi nghiêm trọng khi nạp dữ liệu từ hệ thống Database: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    public void refreshTableData() {
        loadRealDataToTable();
    }
}
