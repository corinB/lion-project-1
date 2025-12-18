package org.example.project_jpa.dto.item;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 상품 등록 요청 DTO (추상 클래스 - 공통 필드)
 * Book, Album, Movie가 상속
 */
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class ItemCreateRequest {

    @NotBlank(message = "상품명은 필수입니다")
    private String name;

    @Min(value = 0, message = "가격은 0 이상이어야 합니다")
    private int price;

    @Min(value = 0, message = "재고는 0 이상이어야 합니다")
    private int stockQuantity;
}
