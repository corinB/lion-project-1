package org.example.project_jpa.dto.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Order;
import org.example.project_jpa.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * 주문 조회 응답 DTO
 * 목록 조회 시 사용
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private Long memberId;
    private String memberName;
    private OrderStatus status;
    private int orderItemCount; // 주문 상품 개수
    private LocalDateTime createdAt;

    /**
     * Entity → DTO 변환
     */
    public static OrderResponse fromEntity(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .memberId(order.getMember().getId())
                .memberName(order.getMember().getName())
                .status(order.getStatus())
                .orderItemCount(order.getOrderItems().size())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
