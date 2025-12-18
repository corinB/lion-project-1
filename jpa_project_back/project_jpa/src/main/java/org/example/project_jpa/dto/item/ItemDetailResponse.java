package org.example.project_jpa.dto.item;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Item;
import org.example.project_jpa.domain.items.Album;
import org.example.project_jpa.domain.items.Book;
import org.example.project_jpa.domain.items.Movie;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 상품 상세 조회 응답 DTO
 * 타입별 세부 정보 포함
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemDetailResponse {

    private Long id;
    private String name;
    private int price;
    private int stockQuantity;
    private String itemType; // BOOK, ALBUM, MOVIE
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 타입별 세부 정보 (Map으로 동적 처리)
    private Map<String, String> details;

    /**
     * Entity → DTO 변환
     */
    public static ItemDetailResponse fromEntity(Item item) {
        Map<String, String> details = new HashMap<>();

        // 타입별 세부 정보 추가
        if (item instanceof Book book) {
            details.put("author", book.getAuthor());
            details.put("isbn", book.getIsbn());
        } else if (item instanceof Album album) {
            details.put("artist", album.getArtist());
            if (album.getEtc() != null) {
                details.put("etc", album.getEtc());
            }
        } else if (item instanceof Movie movie) {
            details.put("director", movie.getDirector());
            details.put("actor", movie.getActor());
        }

        return ItemDetailResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .price(item.getPrice())
                .stockQuantity(item.getStockQuantity())
                .itemType(item.getClass().getSimpleName().toUpperCase())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .details(details)
                .build();
    }
}
