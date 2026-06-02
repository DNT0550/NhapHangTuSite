package com.nhaphangtusite.view;

import javax.swing.JFrame;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class FrameFactory {

    @Autowired
    private ApplicationContext context; // Tận dụng Spring Container để lấy Bean khi cần

    /**
     * Tạo hoặc lấy ra màn hình dựa trên tên định danh (Mẫu Factory)
     */
    public JFrame createFrame(String frameType) {
        switch (frameType.toUpperCase()) {
            case "ORDER_DASHBOARD":
                return context.getBean(OrderDashboardFrame.class);
            case "ALLOCATION_PROCESS":
                return context.getBean(AllocationProcessFrame.class);
            case "TRANSPORT_DETAILS":
                return context.getBean(TransportDetailsFrame.class);
            // KHI HỆ THỐNG MỞ RỘNG: Bạn chỉ cần thêm các case giao diện mới vào đây
            // case "REPORT": return context.getBean(ReportFrame.class);
            default:
                throw new IllegalArgumentException("Loại màn hình không hợp lệ: " + frameType);
        }
    }
}
