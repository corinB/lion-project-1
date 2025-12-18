package org.example.project_jpa.dto.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Category;
import org.example.project_jpa.dto.item.ItemResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 카테고리 상세 조회 응답 DTO
 * 카테고리에 속한 상품 목록 포함
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDetailResponse {

    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ItemResponse> items; // 카테고리에 속한 상품 목록

    /**
     * Entity → DTO 변환
     */
    public static CategoryDetailResponse fromEntity(Category category) {
        List<ItemResponse> items = category.getCategoryMaps().stream()
                .map(categoryMap -> ItemResponse.fromEntity(categoryMap.getItem()))
                .collect(Collectors.toList());

        return CategoryDetailResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .items(items)
                .build();
    }
}