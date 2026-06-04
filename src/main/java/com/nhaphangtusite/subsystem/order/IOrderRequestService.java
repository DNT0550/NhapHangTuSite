package com.nhaphangtusite.subsystem.order;

import java.util.List;

import com.nhaphangtusite.model.OrderRequest;

public interface IOrderRequestService {
    List<OrderRequest> getAllOrderRequests();
    
    void updateItemStatusToPendingResponse(String requestId, String sku);
    
    void finalizeOrderStateToSuccess(String requestId, String sku);
    
    void resetItemStatusToAllocating(String requestId, String itemCode);
}