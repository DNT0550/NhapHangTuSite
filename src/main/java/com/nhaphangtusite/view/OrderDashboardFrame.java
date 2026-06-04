package com.nhaphangtusite.view;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nhaphangtusite.model.OrderRequest;
import com.nhaphangtusite.model.OrderRequestItem;
import com.nhaphangtusite.subsystem.allocation.IAllocationService;
import com.nhaphangtusite.subsystem.order.IOrderRequestService;
import com.nhaphangtusite.view.action.DeleteProposalAction;
import com.nhaphangtusite.view.action.EditProposalAction;
import com.nhaphangtusite.view.component.OrderDashboardView;          

@Component
public class OrderDashboardFrame extends JFrame {

    private final NavigationController navigationController; 

    private final IOrderRequestService orderRequestService;
    private final IAllocationService allocationService; 
    private final OrderDashboardView view = new OrderDashboardView(); 

    // Khai báo các lớp Engine hành động nghiệp vụ tách rời
    private DeleteProposalAction deleteAction;
    private EditProposalAction editAction;

    @Autowired
    public OrderDashboardFrame(IOrderRequestService orderRequestService, IAllocationService allocationService, NavigationController navigationController) {
        this.orderRequestService = orderRequestService;
        this.allocationService = allocationService;
        this.navigationController = navigationController;

        setTitle("Logistics Pro - Hệ Thống Quản Lý Đặt Hàng");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Gắn trực tiếp view vào Frame
        setContentPane(view); 

        // Đăng ký sự kiện điều hướng mặc định khi bấm nút Phân bổ (lấy trực tiếp từ view)
        view.btnGoToAllocate.addActionListener(e -> handleAllocateNavigation());

        // 🚀 TÍCH HỢP MỚI: Đăng ký sự kiện cho nút Xem chi tiết vận tải có sẵn trong View
        view.btnViewTransport.addActionListener(e -> handleViewTransportNavigation());

        // Bắt sự kiện Double-Click trực tiếp trên bảng để xem nhanh phương án vận tải (Tính năng phụ trợ)
        view.tblRequests.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { 
                    handleViewTransportNavigation();
                }
            }
        });

        // Tự động nạp dữ liệu từ DB lên bảng Grid lúc khởi động
        loadRealDataToTable();

        // Khởi tạo và liên kết các luồng xử lý hành động nghiệp vụ
        setupActions();
    }

    /**
     * Khởi tạo thực thể 2 lớp nghiệp vụ rời và gắn sự kiện Click thông qua biểu thức Lambda
     */
    public void setupActions() {
        this.deleteAction = new DeleteProposalAction(this, allocationService);
        this.editAction = new EditProposalAction(this, allocationService, navigationController);

        // Lắng nghe trực tiếp từ bộ nút trong lớp View
        view.btnDeleteProposal.addActionListener(e -> deleteAction.execute(view.tblRequests.getSelectedRow()));
        view.btnEditProposal.addActionListener(e -> editAction.execute(view.tblRequests.getSelectedRow()));
    }

    /**
     * Logic bấm nút Phân bổ: Chặn nếu đơn hàng đã được chốt phê duyệt hoặc đã gửi phương án
     */
    private void handleAllocateNavigation() {
        int selectedRow = view.tblRequests.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng mặt hàng trên bảng!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = view.tableModel.getValueAt(selectedRow, 6).toString();
        
        if ("DA_XAC_NHAN".equals(status) || "COMPLETED".equals(status)) {
            JOptionPane.showMessageDialog(this, "🔒 Đơn hàng đã được xác nhận phê duyệt, không thể phân bổ lại!", "Khóa hệ thống", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if ("DANG_CHO_PHAN_HOI".equals(status)) {
            JOptionPane.showMessageDialog(this, 
                    "⚠️ Mặt hàng này đã gửi phương án phân bổ đi rồi!\nVui lòng chọn chức năng [SỬA ĐỀ XUẤT] hoặc [XÓA ĐỀ XUẤT] để thay đổi,\nhoặc bấm [XEM CHI TIẾT VẬN TẢI].", 
                    "Trùng lặp phương án", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            OrderRequestItem contextItem = getOrderRequestItemFromRow(selectedRow);
            navigationController.navigateTo(this, "ALLOCATION_PROCESS", contextItem);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi phân tích dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xử lý điều hướng sang màn hình Chi tiết Vận tải (Read-only)
     */
    private void handleViewTransportNavigation() {
        int selectedRow = view.tblRequests.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng mặt hàng trên bảng để xem chi tiết phương án vận tải!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = view.tableModel.getValueAt(selectedRow, 6).toString();
        
        // Ràng buộc nghiêm ngặt: Chỉ xem khi phương án đã được lập và đang gửi đi chờ duyệt
        if (!"DANG_CHO_PHAN_HOI".equals(status)) {
            JOptionPane.showMessageDialog(this, 
                    "Mặt hàng này chưa lập phương án phân bổ đề xuất hoặc đã chốt hoàn thành.\nKhông có dữ liệu vận tải để hiển thị!", 
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            // 1. Trích xuất thông tin ngữ cảnh phẳng từ dòng được chọn
            OrderRequestItem contextItem = getOrderRequestItemFromRow(selectedRow);
            
            // 2. Gọi bộ điều phối Mediator trung tâm, giao phó gói dữ liệu phẳng. 
            navigationController.navigateTo(this, "TRANSPORT_DETAILS", contextItem);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi trích xuất dữ liệu điều hướng vận tải: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    /**
     * Trích xuất dữ liệu dòng chọn từ JTable ép kiểu về Object Entity ngữ cảnh
     */
    public OrderRequestItem getOrderRequestItemFromRow(int selectedRow) throws Exception {
        OrderRequestItem contextItem = new OrderRequestItem();
        OrderRequest mockOrder = new OrderRequest();
        
        mockOrder.setRequestId(view.tableModel.getValueAt(selectedRow, 0).toString()); 
        contextItem.setOrderRequest(mockOrder); 

        contextItem.setMerchandiseCode(view.tableModel.getValueAt(selectedRow, 2).toString()); 
        contextItem.setQuantityOrdered(Double.parseDouble(view.tableModel.getValueAt(selectedRow, 3).toString())); 
        contextItem.setUnit(view.tableModel.getValueAt(selectedRow, 4).toString()); 
        contextItem.setStatus(view.tableModel.getValueAt(selectedRow, 6).toString()); 

        String[] dateParts = view.tableModel.getValueAt(selectedRow, 5).toString().split("/"); 
        contextItem.setDesiredYear(Integer.parseInt(dateParts[0]));
        contextItem.setDesiredMonth(Integer.parseInt(dateParts[1]));
        contextItem.setDesiredDate(Integer.parseInt(dateParts[2]));

        return contextItem;
    }

    /**
     * Đổ dữ liệu phẳng từ database lên JTable thông qua Service của phân hệ
     */
    private void loadRealDataToTable() {
        try {
            view.tableModel.setRowCount(0); 
            List<OrderRequest> realRequests = orderRequestService.getAllOrderRequests();

            for (OrderRequest req : realRequests) {
                if (req.getItems() == null) continue;
                for (OrderRequestItem item : req.getItems()) {
                    view.tableModel.addRow(new Object[]{
                        req.getRequestId(),             // Cột 0
                        req.getSendingDepartment(),     // Cột 1
                        item.getMerchandiseCode(),      // Cột 2
                        item.getQuantityOrdered(),      // Cột 3
                        item.getUnit(),                 // Cột 4
                        item.getFormattedDesiredDate(), // Cột 5
                        item.getStatus()                // Cột 6
                    });
                }
            }
        } catch (Exception ex) {
            System.err.println("Lỗi nạp dữ liệu Database: " + ex.getMessage());
        }
    }
    
    public void refreshTableData() {
        loadRealDataToTable();
    }

    public OrderDashboardView getView() { return view; }
}
