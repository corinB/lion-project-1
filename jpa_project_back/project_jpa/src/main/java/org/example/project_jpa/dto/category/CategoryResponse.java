package org.example.project_jpa.dto.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Category;

import java.time.LocalDateTime;

/**
 * 카테고리 목록 조회 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {

    private Long id;
    private String name;
    private Integer itemCount; // 해당 카테고리의 상품 수
    private LocalDateTime createdAt;

    /**
     * Entity → DTO 변환
     */
    public static CategoryResponse fromEntity(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .itemCount(category.getCategoryMaps().size())
                .createdAt(category.getCreatedAt())
                .build();
    }

    /**
     * Entity → DTO 변환 (상품 수 직접 지정)
     */
    public static CategoryResponse fromEntity(Category category, Integer itemCount) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .itemCount(itemCount)
                .createdAt(category.getCreatedAt())
                .build();
    }
}