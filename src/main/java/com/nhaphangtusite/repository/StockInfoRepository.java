package com.nhaphangtusite.repository;

import com.nhaphangtusite.model.StockInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StockInfoRepository extends JpaRepository<StockInfo, Long> {
    List<StockInfo> findByMerchandiseCode(String merchandiseCode);
}