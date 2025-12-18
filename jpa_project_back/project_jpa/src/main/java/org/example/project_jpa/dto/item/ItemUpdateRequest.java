package org.example.project_jpa.dto.item;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 상품 수정 요청 DTO
 * 공통 필드만 수정 가능 (name, price, stockQuantity)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemUpdateRequest {

    @NotBlank(message = "상품명은 필수입니다")
    private String name;

    @Min(value = 0, message = "가격은 0 이상이어야 합니다")
    private int price;

    @Min(value = 0, message = "재고는 0 이상이어야 합니다")
    private int stockQuantity;
}
