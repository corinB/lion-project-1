package org.example.project_jpa.repository.order;

import org.example.project_jpa.domain.Order;
import org.example.project_jpa.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long>, IOrderDSL {

    /**
     * 회원별 주문 수 조회
     */
    int countByMemberId(Long memberId);

    /**
     * 회원별 특정 상태의 주문 수 조회
     */
    int countByMemberIdAndStatus(Long memberId, OrderStatus status);
}