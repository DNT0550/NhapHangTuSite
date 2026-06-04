package com.nhaphangtusite.subsystem.order;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nhaphangtusite.model.OrderRequest;
import com.nhaphangtusite.subsystem.order.repository.OrderRequestItemRepository;
import com.nhaphangtusite.subsystem.order.repository.OrderRequestRepository;

@Service
public class OrderRequestServiceImpl implements IOrderRequestService {

    @Autowired
    private OrderRequestRepository orderRequestRepository;
    
    @Autowired 
    private OrderRequestItemRepository orderRequestItemRepository;

    @Override
    @Transactional(readOnly = true)
    public List<OrderRequest> getAllOrderRequests() {
        return orderRequestRepository.findAllWithItems();
    }
    
    @Override
    @Transactional
    public void updateItemStatusToPendingResponse(String requestId, String sku) {
        orderRequestItemRepository.updateItemStatus(requestId, sku, "DANG_CHO_PHAN_HOI");
    }
    
    @Override
    @Transactional
    public void finalizeOrderStateToSuccess(String requestId, String sku) {
        orderRequestItemRepository.updateItemStatus(requestId, sku, "HOAN_THANH");
    }

    @Override
    public void resetItemStatusToAllocating(String requestId, String itemCode) {
        // Gọi xuống Repository đổi trạng thái về "DANG_PHAN_BO"
        int rows = orderRequestItemRepository.updateItemStatus(requestId, itemCode, "DANG_PHAN_BO");
        if (rows == 0) {
            throw new RuntimeException("Không tìm thấy mặt hàng để reset trạng thái!");
        }
    }
}