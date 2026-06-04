package com.nhaphangtusite.view.component;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TransportDetailsView extends JPanel {

    public final JTable tblTransport = new JTable();
    public final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"MÃ SITE", "MÃ MẶT HÀNG", "SỐ LƯỢNG", "ĐƠN VỊ", "PHƯƠNG THỨC VẬN TẢI", "NGÀY GIAO DỰ KIẾN"}, 0
    );
    public final JLabel lblTitle = new JLabel("Chi Tiết Phương Án Vận Tải - Đang tải dữ liệu...", SwingConstants.LEFT);
    public final JLabel lblRouteInfo = new JLabel("<html>Khởi hành: <b>Các Site Kho phân bổ</b><br>Đích đến: <b>Trung Tâm Điều Phối Hệ Thống</b></html>");
    public final JLabel lblTimeInfo = new JLabel("<html>Phương thức tối ưu: <font color='blue'><b>Đang tính toán</b></font></html>");
    
    public final JButton btnBackToDashboard = new JButton("🏠 Quay Lại Màn Hình Chính");
    public final JButton btnPrint = new JButton("🖨️ In Phương Án");

    public TransportDetailsView() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(244, 245, 247));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Thiết lập lề chung cho toàn panel, bỏ wrapper

        // 1. THANH TIÊU ĐỀ & THÔNG TIN CHUNG (NORTH)
        JPanel panelHeader = new JPanel(new BorderLayout(0, 10));
        panelHeader.setOpaque(false);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        panelHeader.add(lblTitle, BorderLayout.NORTH);

        JPanel panelRoute = new JPanel(new GridLayout(1, 2, 20, 0));
        panelRoute.setBackground(Color.WHITE);
        panelRoute.setBorder(BorderFactory.createTitledBorder("Thông tin tổng quan hành trình thực tế"));
        panelRoute.add(lblRouteInfo);
        panelRoute.add(lblTimeInfo);
        panelHeader.add(panelRoute, BorderLayout.CENTER);
        add(panelHeader, BorderLayout.NORTH);

        // 2. BẢNG DỮ LIỆU VẬN TẢI (CENTER)
        tblTransport.setModel(tableModel);
        tblTransport.setRowHeight(35);
        JScrollPane scrollPane = new JScrollPane(tblTransport);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(218, 220, 224), 1));
        add(scrollPane, BorderLayout.CENTER);

        // 3. THANH ĐIỀU KHIỂN NÚT BẤM (SOUTH)
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelFooter.setOpaque(false);
        
        btnBackToDashboard.setFocusPainted(false);
        btnBackToDashboard.setBackground(new Color(0, 82, 204));
        btnBackToDashboard.setForeground(Color.WHITE);
        btnBackToDashboard.setFont(new Font("Arial", Font.BOLD, 13));
        
        btnPrint.setFocusPainted(false);
        panelFooter.add(btnPrint);
        panelFooter.add(btnBackToDashboard);
        add(panelFooter, BorderLayout.SOUTH);
    }
}
