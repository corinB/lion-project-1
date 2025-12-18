package org.example.project_jpa.dto.item;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Item;

import java.time.LocalDateTime;

/**
 * 상품 조회 응답 DTO
 * 목록 조회 시 사용
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemResponse {

    private Long id;
    private String name;
    private int price;
    private int stockQuantity;
    private String itemType; // BOOK, ALBUM, MOVIE
    private LocalDateTime createdAt;

    /**
     * Entity → DTO 변환
     */
    public static ItemResponse fromEntity(Item item) {
        return ItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .price(item.getPrice())
                .stockQuantity(item.getStockQuantity())
                .itemType(item.getClass().getSimpleName().toUpperCase()) // Book → BOOK
                .createdAt(item.getCreatedAt())
                .build();
    }
}
