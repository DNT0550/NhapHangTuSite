package com.nhaphangtusite.view.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class OrderDashboardView extends JPanel {

    public final JTable tblRequests;
    public final DefaultTableModel tableModel;
    
    // Khai báo hệ thống nút bấm chức năng ở phạm vi public
    public final JButton btnGoToAllocate = new JButton("👉 Tiến Hành Phân Bổ");
    public final JButton btnEditProposal = new JButton("✏️ Sửa Đề Xuất");
    public final JButton btnDeleteProposal = new JButton("🗑️ Xóa Đề Xuất");
    public final JButton btnViewTransport = new JButton("🚚 Xem Chi Tiết Vận Tải"); // 💡 MỚI: Nút xem phương án vận tải

    // Thanh chứa (Toolbar) bọc toàn bộ nút chức năng phía dưới đáy giao diện
    public final JPanel panelControl;

    // Bảng mã màu UI giao diện phẳng
    private final Color BLUE_CARD = new Color(0, 82, 204);
    private final Color BACKGROUND_GRAY = new Color(244, 245, 247);
    private final Color EDIT_ORANGE = new Color(230, 126, 34);  // Màu cam cho hành động Sửa
    private final Color DELETE_RED = new Color(211, 47, 47);    // Màu đỏ cho hành động Xóa
    private final Color VIEW_GREEN = new Color(46, 139, 87);    // 💡 MỚI: Màu xanh lá (SeaGreen) cho hành động Xem

    public OrderDashboardView() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND_GRAY);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. THANH TIÊU ĐỀ (HEADER CARD) - Kéo giãn full bề ngang
        JPanel cardKpi = new JPanel(new BorderLayout());
        cardKpi.setBackground(BLUE_CARD);
        cardKpi.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        
        JLabel lblKpiTitle = new JLabel("DANH SÁCH YÊU CẦU ĐẶT HÀNG TỪ SALES");
        lblKpiTitle.setForeground(Color.WHITE);
        lblKpiTitle.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JLabel lblKpiValue = new JLabel("Dữ liệu trực tiếp hệ thống");
        lblKpiValue.setFont(new Font("Arial", Font.BOLD, 22));
        lblKpiValue.setForeground(Color.WHITE);
        
        cardKpi.add(lblKpiTitle, BorderLayout.NORTH);
        cardKpi.add(lblKpiValue, BorderLayout.CENTER);
        add(cardKpi, BorderLayout.NORTH);

        // 2. BẢNG DỮ LIỆU JTABLE (CENTER) - Tự động giãn rộng ra toàn bộ màn hình
        String[] columns = {"MÃ YÊU CẦU", "BỘ PHẬN GỬI", "MÃ HÀNG (SKU)", "SỐ LƯỢNG ĐẶT", "ĐƠN VỊ", "NGÀY NHẬN MONG MUỐN", "TRẠNG THÁI"};
        tableModel = new DefaultTableModel(columns, 0);
        tblRequests = new JTable(tableModel);
        tblRequests.setRowHeight(40);
        
        JScrollPane scrollPane = new JScrollPane(tblRequests);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(218, 220, 224), 1));
        add(scrollPane, BorderLayout.CENTER);

        // 3. THANH ĐIỀU KHIỂN CHỨA NÚT BẤM (SOUTH) - Gom cụm hành động gọn gàng
        panelControl = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelControl.setBackground(BACKGROUND_GRAY);

        // Cấu hình Style UI thống nhất cho nút: TIẾN HÀNH PHÂN BỔ
        btnGoToAllocate.setFont(new Font("Arial", Font.BOLD, 14));
        btnGoToAllocate.setBackground(BLUE_CARD);
        btnGoToAllocate.setForeground(Color.WHITE);
        btnGoToAllocate.setFocusPainted(false);
        btnGoToAllocate.setPreferredSize(new Dimension(210, 48));

        // Cấu hình Style UI thống nhất cho nút: SỬA ĐỀ XUẤT
        btnEditProposal.setFont(new Font("Arial", Font.BOLD, 14));
        btnEditProposal.setBackground(EDIT_ORANGE);
        btnEditProposal.setForeground(Color.WHITE);
        btnEditProposal.setFocusPainted(false);
        btnEditProposal.setPreferredSize(new Dimension(150, 48));

        // Cấu hình Style UI thống nhất cho nút: XÓA ĐỀ XUẤT
        btnDeleteProposal.setFont(new Font("Arial", Font.BOLD, 14));
        btnDeleteProposal.setBackground(DELETE_RED);
        btnDeleteProposal.setForeground(Color.WHITE);
        btnDeleteProposal.setFocusPainted(false);
        btnDeleteProposal.setPreferredSize(new Dimension(150, 48));

        // 💡 MỚI: Cấu hình Style UI thống nhất cho nút: XEM CHI TIẾT VẬN TẢI
        btnViewTransport.setFont(new Font("Arial", Font.BOLD, 14));
        btnViewTransport.setBackground(VIEW_GREEN);
        btnViewTransport.setForeground(Color.WHITE);
        btnViewTransport.setFocusPainted(false);
        btnViewTransport.setPreferredSize(new Dimension(210, 48));

        // Đẩy tuần tự các nút vào thanh điều khiển (Xếp từ trái sang phải)
        panelControl.add(btnGoToAllocate);
        panelControl.add(btnViewTransport);  // 💡 Xếp cạnh nút phân bổ để gom nhóm hành động xem/tạo phương án
        panelControl.add(btnEditProposal);
        panelControl.add(btnDeleteProposal);

        // Gắn toàn bộ thanh điều khiển xuống đáy của BorderLayout
        add(panelControl, BorderLayout.SOUTH);
    }
}