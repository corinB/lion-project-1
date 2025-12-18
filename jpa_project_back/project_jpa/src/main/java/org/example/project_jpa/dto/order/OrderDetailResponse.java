package org.example.project_jpa.dto.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Order;
import org.example.project_jpa.domain.OrderItem;
import org.example.project_jpa.dto.common.AddressDto;
import org.example.project_jpa.enums.DeliveryStatus;
import org.example.project_jpa.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 주문 상세 조회 응답 DTO
 * 주문 상품 목록 및 배송 정보 포함
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponse {

    private Long id;
    private Long memberId;
    private String memberName;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 주문 상품 목록
    private List<OrderItemInfo> orderItems;

    // 배송 정보
    private DeliveryInfo delivery;

    // 총 주문 금액
    private int totalPrice;

    /**
     * Entity → DTO 변환
     */
    public static OrderDetailResponse fromEntity(Order order) {
        return OrderDetailResponse.builder()
                .id(order.getId())
                .memberId(order.getMember().getId())
                .memberName(order.getMember().getName())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .orderItems(order.getOrderItems().stream()
                        .map(OrderItemInfo::fromEntity)
                        .collect(Collectors.toList()))
                .delivery(DeliveryInfo.fromEntity(order.getDelivery()))
                .totalPrice(order.getTotalPrice())
                .build();
    }

    /**
     * 주문 상품 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemInfo {
        private Long orderItemId;
        private Long itemId;
        private String itemName;
        private int orderPrice;
        private int quantity;
        private int totalPrice; // orderPrice * quantity

        public static OrderItemInfo fromEntity(OrderItem orderItem) {
            return OrderItemInfo.builder()
                    .orderItemId(orderItem.getId())
                    .itemId(orderItem.getItem().getId())
                    .itemName(orderItem.getItem().getName())
                    .orderPrice(orderItem.getPrice())
                    .quantity(orderItem.getQuantity())
                    .totalPrice(orderItem.getTotalPrice())
                    .build();
        }
    }

    /**
     * 배송 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeliveryInfo {
        private Long deliveryId;
        private AddressDto address;
        private DeliveryStatus status;

        public static DeliveryInfo fromEntity(org.example.project_jpa.domain.Delivery delivery) {
            return DeliveryInfo.builder()
                    .deliveryId(delivery.getId())
                    .address(AddressDto.fromEntity(delivery.getAddress()))
                    .status(delivery.getStatus())
                    .build();
        }
    }
}
