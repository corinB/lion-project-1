package org.example.project_jpa.dto.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 주문 상품 요청 DTO
 * 주문 생성 시 사용
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {

    @NotNull(message = "상품 ID는 필수입니다")
    private Long itemId;

    @Min(value = 1, message = "수량은 1 이상이어야 합니다")
    private int quantity;

    @Min(value = 0, message = "가격은 0 이상이어야 합니다")
    private int orderPrice;
}
