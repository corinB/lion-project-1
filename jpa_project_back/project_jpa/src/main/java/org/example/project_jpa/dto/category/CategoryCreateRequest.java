package org.example.project_jpa.dto.category;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Category;

/**
 * 카테고리 생성 요청 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryCreateRequest {

    @NotBlank(message = "카테고리 이름은 필수입니다")
    private String name;

    /**
     * DTO → Entity 변환
     */
    public Category toEntity() {
        return Category.builder()
                .name(name)
                .build();
    }
}