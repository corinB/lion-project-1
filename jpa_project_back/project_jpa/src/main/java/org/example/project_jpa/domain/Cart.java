package org.example.project_jpa.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "carts")
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    private int quantity;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * 장바구니 상품 수량 증가
     */
    public void addQuantity(int quantity) {
        this.quantity += quantity;
    }

    /**
     * 장바구니 상품 수량 변경
     */
    public void updateQuantity(int quantity) {
        this.quantity = quantity;
    }


    public static Cart createCart(Member member, Item item, int quantity) {
        return Cart.builder()
                .member(member)
                .item(item)
                .quantity(quantity)
                .build();
    }

    public void removeCart() {
        this.member.removeCart(this);
    }
}