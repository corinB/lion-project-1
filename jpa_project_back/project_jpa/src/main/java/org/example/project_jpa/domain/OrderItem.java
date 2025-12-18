package org.example.project_jpa.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Getter
@Setter
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private  Item item;

    private int quantity;
    private int price;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // 비즈니스 로직: 주문상품 생성 (정적 팩토리 메서드)
    public static OrderItem createOrderItem(Item item, int orderPrice, int count) {
        OrderItem orderItem = OrderItem.builder()
                .item(item)
                .price(orderPrice)
                .quantity(count)
                .build();

        // 재고 감소
        item.removeStock(count);
        return orderItem;
    }

    // 비즈니스 로직: 주문 취소
    public void cancel() {
        // 재고 복구
        getItem().addStock(quantity);
    }

    // 비즈니스 로직: 주문 가격 조회
    public int getTotalPrice() {
        return getPrice() * getQuantity();
    }
}
