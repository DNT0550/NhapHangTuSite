package com.nhaphangtusite.subsystem.allocation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nhaphangtusite.model.AllocationPlanItem;

@Repository
public interface AllocationPlanRepository extends JpaRepository<AllocationPlanItem, Long> {
    
    List<AllocationPlanItem> findByRequestIdAndMerchandiseCode(String requestId, String merchandiseCode);

    @Query("SELECT COUNT(a) FROM AllocationPlanItem a " +
           "WHERE a.requestId = :requestId AND a.merchandiseCode = :sku AND a.approvalStatus != 'DA_CHAP_NHAN'")
    long countUnapprovedItems(@Param("requestId") String requestId, @Param("sku") String sku);
    
    @Modifying
    void deleteByRequestIdAndMerchandiseCode(String requestId, String merchandiseCode);
}
