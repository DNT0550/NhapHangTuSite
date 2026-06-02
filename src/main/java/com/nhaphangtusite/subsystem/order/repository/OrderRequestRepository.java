package com.nhaphangtusite.subsystem.order.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.nhaphangtusite.model.OrderRequest;

@Repository
public interface OrderRequestRepository extends JpaRepository<OrderRequest, String> {
    @Query("SELECT DISTINCT o FROM OrderRequest o LEFT JOIN FETCH o.items")
    List<OrderRequest> findAllWithItems();
}
