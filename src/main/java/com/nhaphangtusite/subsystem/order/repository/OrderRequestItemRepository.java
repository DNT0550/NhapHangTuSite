package com.nhaphangtusite.subsystem.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nhaphangtusite.model.OrderRequestItem;

@Repository
public interface OrderRequestItemRepository extends JpaRepository<OrderRequestItem, Long> {
    @Modifying
    @Query("UPDATE OrderRequestItem o SET o.status = :status " +
           "WHERE o.orderRequest.requestId = :requestId AND o.merchandiseCode = :sku")
    int updateItemStatus(@Param("requestId") String requestId, 
                         @Param("sku") String sku, 
                         @Param("status") String status);
}