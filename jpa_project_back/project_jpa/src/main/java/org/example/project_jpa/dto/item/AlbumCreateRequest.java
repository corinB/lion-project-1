package org.example.project_jpa.dto.item;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.example.project_jpa.domain.items.Album;

/**
 * 음반 등록 요청 DTO
 */
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AlbumCreateRequest extends ItemCreateRequest {

    @NotBlank(message = "아티스트는 필수입니다")
    private String artist;

    private String etc; // 기타 정보 (선택)

    /**
     * DTO → Entity 변환
     */
    public Album toEntity() {
        return Album.createAlbum(
                getName(),
                getPrice(),
                getStockQuantity(),
                artist,
                etc
        );
    }
}
