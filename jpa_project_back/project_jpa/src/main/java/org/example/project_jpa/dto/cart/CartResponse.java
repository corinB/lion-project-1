package org.example.project_jpa.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Cart;
import org.example.project_jpa.domain.Item;
import org.example.project_jpa.enums.ItemType;

/**
 * 장바구니 조회 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    private Long cartId;
    private Long itemId;
    private String itemName;
    private int itemPrice;
    private ItemType itemType;
    private int quantity;
    private int totalPrice; // itemPrice * quantity

    /**
     * Entity → DTO 변환
     */
    public static CartResponse fromEntity(Cart cart) {
        Item item = cart.getItem();
        return CartResponse.builder()
                .cartId(cart.getId())
                .itemId(item.getId())
                .itemName(item.getName())
                .itemPrice(item.getPrice())
                .itemType(ItemType.valueOf(item.getClass().getSimpleName().toUpperCase()))
                .quantity(cart.getQuantity())
                .totalPrice(item.getPrice() * cart.getQuantity())
                .build();
    }
}
