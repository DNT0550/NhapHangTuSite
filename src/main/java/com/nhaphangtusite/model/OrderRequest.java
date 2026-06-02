package com.nhaphangtusite.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Entity
@Table(name = "order_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    @Id
    @Column(name = "request_id")
    private String requestId;

    @Column(name = "sending_department", nullable = false)
    private String sendingDepartment;

    @Column(name = "status", nullable = false)
    private String status;

    @OneToMany(mappedBy = "orderRequest", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderRequestItem> items;
}
