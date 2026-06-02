package com.nhaphangtusite.view.component;

import java.awt.Color;
import java.util.List;
import com.nhaphangtusite.model.AllocationResult;

public class AllocationFormatter {

    private static final Color SUCCESS_GREEN = new Color(40, 167, 69);

    public static String buildSuggestionHtml(List<AllocationResult> results, double requiredQty, double totalAllocated) {
        if (totalAllocated < requiredQty) {
            return "<html>⚠ Cảnh báo: Lượng hàng tồn kho trên toàn hệ thống không đủ đáp ứng yêu cầu!</html>";
        }

        StringBuilder sb = new StringBuilder("<html>");
        for (AllocationResult res : results) {
            sb.append("✓ Đã phân bổ từ <b>").append(res.getSiteCode())
              .append("</b> số lượng <b>").append(res.getAllocatedQuantity())
              .append("</b> qua <b>").append(res.getDeliveryMeans().toUpperCase()).append("</b>.<br>");
        }
        return sb.append("</html>").toString();
    }

    public static String getStatusText(double totalAllocated, double requiredQty) {
        return totalAllocated >= requiredQty ? "100% ĐÃ KHỚP NGUỒN" : "THIẾU HÀNG TOÀN HỆ THỐNG";
    }

    public static Color getStatusColor(double totalAllocated, double requiredQty) {
        return totalAllocated >= requiredQty ? SUCCESS_GREEN : Color.RED;
    }
}
