package org.example.project_jpa.dto.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 장바구니 담기 요청 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartAddRequest {

    @NotNull(message = "상품 ID는 필수입니다")
    private Long itemId;

    @Min(value = 1, message = "수량은 최소 1개 이상이어야 합니다")
    private int quantity;
}
