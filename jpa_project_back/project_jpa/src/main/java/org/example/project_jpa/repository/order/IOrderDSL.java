package org.example.project_jpa.repository.order;

import org.example.project_jpa.dto.OrderDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IOrderDSL {
    Page<OrderDto> search(OrderSearchVo vo, Pageable pageable);
}