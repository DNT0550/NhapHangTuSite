package com.nhaphangtusite.view.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

public class AllocationProcessView extends JPanel {

    public final JLabel lblTitle = new JLabel("Xử lý Phân bổ Đơn hàng (Đang tải...)");
    public final JPanel panelSitesContainer = new JPanel();
    public final JLabel lblSuggText = new JLabel("<html>Đang tính toán phương án vận chuyển tối ưu...</html>");
    public final JLabel lblTotalRequired = new JLabel("0 PCS");
    public final JLabel lblTotalAllocated = new JLabel("0 PCS");
    public final JLabel lblProgressStatus = new JLabel("ĐANG KIỂM TRA");
    public final JButton btnSubmit = new JButton("🚀 Gửi Yêu Cầu Nhập Hàng & Xem Chi Tiết Vận Tải");
    public final JButton btnBack = new JButton("⬅ Quay lại danh sách");
    public final JButton btnPrevPlan = new JButton("◀ Phương án trước");
    public final JButton btnNextPlan = new JButton("Phương án sau ▶");
    public final JLabel lblPlanTitle = new JLabel("Hiển thị: Phương án 1");

    public AllocationProcessView() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(244, 245, 247));

        // 1. Top Bar (Giữ nguyên)
        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(Color.WHITE);
        panelTop.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        btnBack.setFocusPainted(false);
        panelTop.add(lblTitle, BorderLayout.WEST);
        panelTop.add(btnBack, BorderLayout.EAST);
        add(panelTop, BorderLayout.NORTH);

        // 2. Center Content Split 50/50
        JPanel panelCenter = new JPanel(new GridLayout(1, 2, 20, 0));
        panelCenter.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        panelCenter.setBackground(getBackground());

        // --- KHU VỰC BÊN TRÁI: Danh sách các Site & Thanh điều hướng phương án ---
        JPanel panelLeftSection = new JPanel(new BorderLayout(0, 10));
        panelLeftSection.setBackground(getBackground());

        // THÊM MỚI: Panel điều hướng phương án phân bổ đơn hàng
        JPanel panelNavigation = new JPanel(new BorderLayout(10, 0));
        panelNavigation.setBackground(Color.WHITE);
        panelNavigation.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 220, 224), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10) // Tạo khoảng đệm viền bên trong cho thoáng
        ));
        
        btnPrevPlan.setFont(new Font("Arial", Font.BOLD, 12));
        btnPrevPlan.setFocusPainted(false);
        btnPrevPlan.setPreferredSize(new Dimension(150, 30)); // Đặt kích thước cố định vừa vặn cho nút
        
        btnNextPlan.setFont(new Font("Arial", Font.BOLD, 12));
        btnNextPlan.setFocusPainted(false);
        btnNextPlan.setPreferredSize(new Dimension(150, 30)); // Đặt kích thước cố định vừa vặn cho nút
        
        lblPlanTitle.setFont(new Font("Arial", Font.BOLD, 13));
        lblPlanTitle.setForeground(new Color(32, 33, 36));
        lblPlanTitle.setHorizontalAlignment(SwingConstants.CENTER); // Ép chữ luôn căn chỉnh ngay chính giữa thanh

        // Đổ linh kiện vào theo đúng các hướng cố định để không bao giờ bị đẩy xuống dòng
        panelNavigation.add(btnPrevPlan, BorderLayout.WEST);
        panelNavigation.add(lblPlanTitle, BorderLayout.CENTER);
        panelNavigation.add(btnNextPlan, BorderLayout.EAST);
        
        // Đặt thanh điều hướng lên phía trên cùng của khu vực bên trái
        panelLeftSection.add(panelNavigation, BorderLayout.NORTH);

        // Vùng cuộn chứa danh sách các SiteCard phân bổ
        panelSitesContainer.setLayout(new BoxLayout(panelSitesContainer, BoxLayout.Y_AXIS));
        panelSitesContainer.setBackground(getBackground());
        
        JScrollPane scrollSites = new JScrollPane(panelSitesContainer);
        scrollSites.setBorder(BorderFactory.createLineBorder(new Color(218, 220, 224), 1));
        panelLeftSection.add(scrollSites, BorderLayout.CENTER);
        
        panelCenter.add(panelLeftSection);

        // --- KHU VỰC BÊN PHẢI: Bảng Summary thống kê số liệu (Giữ nguyên) ---
        JPanel panelSummary = new JPanel();
        panelSummary.setLayout(new BoxLayout(panelSummary, BoxLayout.Y_AXIS));
        panelSummary.setBackground(getBackground());

        // Suggestion Component
        JPanel panelSugg = new JPanel(new BorderLayout());
        panelSugg.setBackground(new Color(230, 242, 255));
        panelSugg.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0, 82, 204)), "💡 Gợi ý tối ưu từ hệ thống"));
        lblSuggText.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        lblSuggText.setFont(new Font("Arial", Font.PLAIN, 13));
        panelSugg.add(lblSuggText, BorderLayout.CENTER);
        panelSummary.add(panelSugg);
        panelSummary.add(Box.createVerticalStrut(15));

        // Progress Component
        JPanel panelProgress = new JPanel(new GridLayout(3, 2, 10, 10));
        panelProgress.setBackground(Color.WHITE);
        panelProgress.setBorder(BorderFactory.createTitledBorder("Thống kê tiến độ phân bổ thực tế"));
        addStatRow(panelProgress, "  Tổng số lượng yêu cầu từ Sales:", lblTotalRequired);
        addStatRow(panelProgress, "  Số lượng hệ thống đã phân bổ:", lblTotalAllocated);
        addStatRow(panelProgress, "  Trạng thái xử lý:", lblProgressStatus);
        panelSummary.add(panelProgress);
        panelSummary.add(Box.createVerticalStrut(20));

        // Submit Button
        btnSubmit.setBackground(new Color(40, 167, 69));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Arial", Font.BOLD, 14));
        btnSubmit.setFocusPainted(false);
        btnSubmit.setMaximumSize(new Dimension(600, 45));
        panelSummary.add(btnSubmit);

        panelCenter.add(panelSummary);
        add(panelCenter, BorderLayout.CENTER);
    }

    private void addStatRow(JPanel container, String text, JLabel label) {
        container.add(new JLabel(text));
        label.setFont(new Font("Arial", Font.BOLD, 14));
        container.add(label);
    }
}
