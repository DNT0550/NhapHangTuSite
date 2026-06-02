package com.nhaphangtusite.view;

import java.awt.Window;
import java.util.Calendar;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nhaphangtusite.model.AllocationPlan;
import com.nhaphangtusite.model.OrderRequestItem;

@Component
public class NavigationController {

    @Autowired
    private FrameFactory frameFactory;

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
        
        // --- LUỒNG DI CHUYỂN SANG MÀN HÌNH TIẾN TRÌNH PHÂN BỔ ---
        if (toFrame instanceof AllocationProcessFrame) {
            
            // Nhánh A: Luồng đi xuôi (Từ Dashboard sang Phân bổ) -> Cần nạp mới dữ liệu thuật toán
            if (dataContext instanceof OrderRequestItem) {
                OrderRequestItem item = (OrderRequestItem) dataContext;
                try {
                    // Biến đổi 3 trường số nguyên (int) của Entity thành đối tượng java.util.Date chuẩn
                    Calendar calendar = Calendar.getInstance();
                    
                    // Lưu ý kỹ thuật: Tháng trong Java Calendar tính từ 0 đến 11 (Tháng 1 tương ứng với giá trị 0)
                    calendar.set(item.getDesiredYear(), item.getDesiredMonth() - 1, item.getDesiredDate());
                    Date standardDesiredDate = calendar.getTime();

                    // Kích hoạt tính toán thuật toán và nạp phẳng toàn bộ dữ liệu vào AllocationProcessFrame
                    ((AllocationProcessFrame) toFrame).initAllocationData(
                        item.getOrderRequest().getRequestId(), 
                        item.getMerchandiseCode(), 
                        item.getQuantityOrdered(), 
                        item.getUnit(), 
                        standardDesiredDate
                    );
                } catch (Exception ex) {
                    System.err.println("Lỗi đồng bộ chuyển đổi kiểu dữ liệu ngày tháng tại lớp điều hướng: " + ex.getMessage());
                    ex.printStackTrace();
                }
            } 
            // Nhánh B: Luồng đi ngược (Từ Vận tải bấm BACK quay lại Phân bổ)
            else if ("BACK_ACTION".equals(dataContext)) {
                // 💡 KHÔNG GỌI hàm initAllocationData()! 
                // Thao tác này giữ nguyên vẹn mọi trạng thái, danh sách 5 phương án, và phương án đang chọn hiện tại.
            }
        }
        
        // --- LUỒNG DI CHUYỂN SANG MÀN HÌNH CHI TIẾT VẬN TẢI ---
        else if (toFrame instanceof TransportDetailsFrame && dataContext instanceof Object[]) {
            Object[] context = (Object[]) dataContext;
            
            // Rã bưu kiện theo đúng chỉ mục từ 0 đến 4 đã đóng gói tại bước chốt phương án
            String requestId = (String) context[0];
            String itemCode = (String) context[1];
            double requiredQty = (double) context[2];
            String unit = (String) context[3];
            AllocationPlan plan = (AllocationPlan) context[4];

            // Nạp dữ liệu phẳng trực tiếp và chính xác vào hàm khởi tạo của Frame đích
            ((TransportDetailsFrame) toFrame).initTransportDetails(
                requestId,
                itemCode,
                requiredQty,
                unit,
                plan.getDetails() // Trích xuất danh sách kết quả phân bổ List<AllocationResult>
            );
        }
        
        // --- LUỒNG QUAY VỀ MÀN HÌNH CHÍNH (DASHBOARD) SAU KHI GỬI PHÊ DUYỆT ---
        else if (toFrame instanceof OrderDashboardFrame) {
            // Nếu nhận được tín hiệu yêu cầu làm mới từ màn hình vận tải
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