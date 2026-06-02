package com.nhaphangtusite.view.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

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
    public final JButton btnGoToAllocate = new JButton("👉 Tiến Hành Phân Bổ Mặt Hàng Đang Chọn");

    private final Color BLUE_CARD = new Color(0, 82, 204);
    private final Color BACKGROUND_GRAY = new Color(244, 245, 247);

    public OrderDashboardView() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND_GRAY);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. THANH TIÊU ĐỀ (HEADER CARD) - Đã bỏ phần cảnh báo, kéo giãn full bề ngang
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

        // 3. NÚT ĐIỀU HƯỚNG PHÍA DƯỚI (SOUTH)
        btnGoToAllocate.setFont(new Font("Arial", Font.BOLD, 15));
        btnGoToAllocate.setBackground(BLUE_CARD);
        btnGoToAllocate.setForeground(Color.WHITE);
        btnGoToAllocate.setFocusPainted(false);
        btnGoToAllocate.setPreferredSize(new Dimension(0, 48)); // Tăng chiều cao nút bấm cho dễ thao tác
        add(btnGoToAllocate, BorderLayout.SOUTH);
    }
}