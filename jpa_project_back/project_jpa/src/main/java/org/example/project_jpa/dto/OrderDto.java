package org.example.project_jpa.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;
import org.example.project_jpa.enums.OrderStatus;

import java.time.LocalDateTime;

@Getter
public class OrderDto {
    private Long orderId;
    private Long memberId;
    private String memberName;
    private OrderStatus status;
    private LocalDateTime createdAt;

    @QueryProjection
    public OrderDto(Long orderId, Long memberId, String memberName, OrderStatus status, LocalDateTime createdAt) {
        this.orderId = orderId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.status = status;
        this.createdAt = createdAt;
    }
}