package com.nhaphangtusite.view.component;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.nhaphangtusite.model.AllocationResult;

public class SiteAllocationCard extends JPanel {
    
    private final Color BLUE_CARD = new Color(0, 82, 204);

    public SiteAllocationCard(AllocationResult res) {
        // Áp dụng nguyên lý Single Responsibility: Chỉ lo thẩm mỹ và layout của chính cái Card này
        setLayout(new GridLayout(2, 2, 10, 5));
        setBorder(BorderFactory.createTitledBorder("🏢 SITE KHO: " + res.getSiteCode()));
        setBackground(Color.WHITE);
        
        add(new JLabel("  Phương thức vận chuyển khả thi:"));
        JLabel lblDelivery = new JLabel(res.getDeliveryMeans().toUpperCase());
        lblDelivery.setForeground(BLUE_CARD);
        lblDelivery.setFont(new Font("Arial", Font.BOLD, 12));
        add(lblDelivery);
        
        add(new JLabel("  Số lượng thuật toán phân bổ:"));
        JTextField txtAllocated = new JTextField(String.valueOf(res.getAllocatedQuantity()));
        txtAllocated.setEditable(false);
        add(txtAllocated);
    }
}
