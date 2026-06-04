package com.nhaphangtusite.view;

import java.awt.Window;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nhaphangtusite.model.OrderRequestItem;
import com.nhaphangtusite.model.AllocationPlanItem;
import com.nhaphangtusite.model.AllocationResult;
import com.nhaphangtusite.subsystem.allocation.IAllocationService;

@Component
public class NavigationController {

    @Autowired
    private FrameFactory frameFactory;

    @Autowired
    private IAllocationService allocationService; // 💡 TIÊM THÊM: Dùng để truy vấn dữ liệu cũ phục vụ việc hiển thị

    /**
     * Hàm điều hướng tập trung bóc tách dữ liệu và quản trị trạng thái (Mẫu thiết kế Mediator)
     */
    public void navigateTo(Object fromFrame, String toFrameType, Object dataContext) {
        // 1. Tìm kiếm và ẩn màn hình hiện tại đi để dọn dẹp không gian hiển thị
        if (fromFrame instanceof Window) {
            ((Window) fromFrame).setVisible(false);
        }

        // 2. Lấy hoặc khởi tạo instance của màn hình đích thông qua Factory quản lý
        var toFrame = frameFactory.createFrame(toFrameType);

        // 3. Xử lý logic truyền nhận dữ liệu ngữ cảnh đặc thù theo từng luồng
        
        // --- LUỒNG DI CHUYỂN SANG MÀN HÌNH TIẾN TRÌNH PHÂN BỔ (TẠO MỚI / SỬA) ---
        if (toFrame instanceof AllocationProcessFrame) { 
            if (dataContext instanceof OrderRequestItem) {
                OrderRequestItem item = (OrderRequestItem) dataContext;
                try {
                    Calendar calendar = Calendar.getInstance();
                    calendar.set(item.getDesiredYear(), item.getDesiredMonth() - 1, item.getDesiredDate());
                    Date standardDesiredDate = calendar.getTime();

                    ((AllocationProcessFrame) toFrame).initAllocationData(
                        item.getOrderRequest().getRequestId(), 
                        item.getMerchandiseCode(), 
                        item.getQuantityOrdered(), 
                        item.getUnit(), 
                        standardDesiredDate
                    );
                } catch (Exception ex) {
                    System.err.println("Lỗi đồng bộ kiểu dữ liệu ngày: " + ex.getMessage());
                }
            } 
            else if ("BACK_ACTION".equals(dataContext)) {
                // Không thao tác dữ liệu, giữ nguyên form
            }
        }
        
        // --- 🚀 LUỒNG MỚI: TỪ DASHBOARD SANG XEM CHI TIẾT VẬN TẢI ---
        else if (toFrame instanceof TransportDetailsFrame && dataContext instanceof OrderRequestItem) {
            OrderRequestItem item = (OrderRequestItem) dataContext;
            String requestId = item.getOrderRequest().getRequestId();
            String itemCode = item.getMerchandiseCode();

            try {
                // 1. Lấy danh sách các bản ghi phân bổ cũ dưới Database lên
                List<AllocationPlanItem> savedItems = allocationService.findSavedPlanItems(requestId, itemCode);
                
                // 2. Ánh xạ dữ liệu Entity từ DB ngược sang định dạng AllocationResult của thuật toán để Frame hiển thị được
                List<AllocationResult> results = new ArrayList<>();
                if (savedItems != null) {
                    for (AllocationPlanItem savedItem : savedItems) {
                        AllocationResult res = new AllocationResult();
                        res.setSiteCode(savedItem.getSiteCode());
                        res.setAllocatedQuantity(savedItem.getQuantity());
                        res.setDeliveryMeans(savedItem.getDeliveryMeans());
                        results.add(res);
                    }
                }

                // 3. Đẩy thẳng dữ liệu sau bóc tách vào hàm khởi tạo hiển thị thuần túy (Read-only) của TransportDetailsFrame
                ((TransportDetailsFrame) toFrame).initTransportDetails(
                    requestId,
                    itemCode,
                    item.getQuantityOrdered(),
                    item.getUnit(),
                    results
                );
            } catch (Exception ex) {
                System.err.println("Lỗi khi tải phương án vận tải từ Database: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
        
        // --- LUỒNG QUAY VỀ MÀN HÌNH CHÍNH (DASHBOARD) ---
        else if (toFrame instanceof OrderDashboardFrame) {
            if ("REFRESH_DATA".equals(dataContext)) {
                ((OrderDashboardFrame) toFrame).refreshTableData();
            }
        }

        // 4. Kích hoạt hiển thị màn hình đích lên giao diện cho người dùng tương tác
        if (toFrame instanceof Window) {
            ((Window) toFrame).setVisible(true);
        }
    }
}