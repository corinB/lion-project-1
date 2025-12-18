package org.example.project_jpa.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.example.project_jpa.enums.OrderStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Getter
@Setter
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long id;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @OneToOne(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Delivery delivery;

    @Builder.Default
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @PrePersist
    private void prePersist() {
        this.status = OrderStatus.ORDERED;
    }

    // 비즈니스 로직: 주문 생성
    public static Order createOrder(Member member, Delivery delivery, OrderItem... orderItems) {
        Order order = Order.builder()
                .member(member)
                .delivery(delivery)
                .status(OrderStatus.ORDERED)
                .build();

        delivery.setOrder(order);

        for (OrderItem orderItem : orderItems) {
            order.addOrderItem(orderItem);
        }

        return order;
    }

    // 비즈니스 로직: 카트로 주문 생성
    public static Order createOrder(Member member, Delivery delivery, Cart ... carts){
        Order order = Order.builder()
                .member(member)
                .delivery(delivery)
                .status(OrderStatus.ORDERED)
                .build();

        delivery.setOrder(order);

        for (Cart cart : carts) {
            // 재고 차감 로직
            OrderItem orderItem = OrderItem.createOrderItem(
                    cart.getItem(),
                    cart.getItem().getPrice(),
                    cart.getQuantity()
            );
            order.addOrderItem(orderItem);
        }
        return order;
    }

    // 양방향 연관관계 편의 메서드
    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
    }

    // 비즈니스 로직: 주문 취소
    public void cancel() {
        // 배송이 이미 시작된 경우 취소 불가
        if (delivery.getStatus() == org.example.project_jpa.enums.DeliveryStatus.COMPLETED) {
            throw new IllegalStateException("이미 배송이 완료된 상품은 취소가 불가능합니다.");
        }

        // 주문 상태를 취소로 변경
        this.setStatus(OrderStatus.CANCELLED);

        // 모든 주문 상품의 재고를 원복
        for (OrderItem orderItem : orderItems) {
            orderItem.cancel();
        }
    }

    // 비즈니스 로직: 전체 주문 가격 조회
    public int getTotalPrice() {
        return orderItems.stream()
                .mapToInt(OrderItem::getTotalPrice)
                .sum();
    }

    // 비즈니스 로직: 주문 상태 업데이트
    public void updateOderState(){
        this.status = switch (delivery.getStatus()){
            case READY, IN_PROGRESS ->  OrderStatus.ORDERED;
            case  CANCELLED ->  OrderStatus.CANCELLED;
            case COMPLETED ->   OrderStatus.DELIVERED;
            default -> null;
        };
    }
}
