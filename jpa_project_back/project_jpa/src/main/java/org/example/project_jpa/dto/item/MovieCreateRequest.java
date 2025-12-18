package org.example.project_jpa.dto.item;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.example.project_jpa.domain.items.Movie;

/**
 * 영화 등록 요청 DTO
 */
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MovieCreateRequest extends ItemCreateRequest {

    @NotBlank(message = "감독은 필수입니다")
    private String director;

    @NotBlank(message = "배우는 필수입니다")
    private String actor;

    /**
     * DTO → Entity 변환
     */
    public Movie toEntity() {
        return Movie.createMovie(
                getName(),
                getPrice(),
                getStockQuantity(),
                director,
                actor
        );
    }
}
