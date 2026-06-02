package com.nhaphangtusite.view.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class TransportDetailsView extends JPanel {

    public final JTable tblTransport;
    public final DefaultTableModel tableModel;
    public final JLabel lblTitle = new JLabel("Chi Tiết Phương Án Vận Tải - Đang tải dữ liệu...");
    public final JLabel lblRouteInfo = new JLabel("<html>Khởi hành: <b>Các Site Kho phân bổ</b><br>Đích đến: <b>Trung Tâm Điều Phối Hệ Thống</b></html>");
    public final JLabel lblTimeInfo = new JLabel("<html>Phương thức tối ưu: <font color='blue'><b>Đang tính toán</b></font></html>");
    
    public final JButton btnBack = new JButton("🔄 Quay Lại Chỉnh Sửa Phân Bổ");
    public final JButton btnPrint = new JButton("🖨️ In Phương Án");
    
    public final JButton btnApprove = new JButton("🚀 Gửi Yêu Cầu Phê Duyệt Tới Các Site");

    public TransportDetailsView() {
        setLayout(new BorderLayout(15, 15));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        panelHeader.add(lblTitle, BorderLayout.WEST);

        JPanel panelRoute = new JPanel(new GridLayout(1, 2, 20, 0));
        panelRoute.setBorder(BorderFactory.createTitledBorder("Thông tin tổng quan hành trình thực tế"));
        panelRoute.add(lblRouteInfo);
        panelRoute.add(lblTimeInfo);
        panelHeader.add(panelRoute, BorderLayout.SOUTH);
        add(panelHeader, BorderLayout.NORTH);

        String[] columns = {"MÃ SITE", "MÃ MẶT HÀNG", "SỐ LƯỢNG", "ĐƠN VỊ", "PHƯƠNG THỨC VẬN TẢI", "NGÀY GIAO DỰ KIẾN"};
        tableModel = new DefaultTableModel(columns, 0);
        tblTransport = new JTable(tableModel);
        tblTransport.setRowHeight(35);
        JScrollPane scrollPane = new JScrollPane(tblTransport);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        add(scrollPane, BorderLayout.CENTER);

        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        btnBack.setFocusPainted(false);
        btnPrint.setFocusPainted(false);
        btnApprove.setFocusPainted(false);
        
        btnApprove.setBackground(new Color(40, 167, 69));
        btnApprove.setForeground(Color.WHITE);
        btnApprove.setFont(new Font("Arial", Font.BOLD, 13));

        panelFooter.add(btnBack);
        panelFooter.add(btnPrint);
        panelFooter.add(btnApprove);
        add(panelFooter, BorderLayout.SOUTH);
    }
}
