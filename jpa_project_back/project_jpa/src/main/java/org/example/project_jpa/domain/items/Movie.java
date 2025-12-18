package org.example.project_jpa.domain.items;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.project_jpa.domain.Item;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@DiscriminatorValue("MOVIE")
@Table(name = "movies")
public class Movie extends Item {

    private String director;
    private String actor;

    /**
     * 영화 생성 정적 팩토리 메서드
     *
     * @param name 영화명
     * @param price 가격
     * @param stockQuantity 재고 수량
     * @param director 감독
     * @param actor 배우
     * @return 생성된 Movie 엔티티
     */
    public static Movie createMovie(String name, int price, int stockQuantity,
                                    String director, String actor) {
        return Movie.builder()
                .name(name)
                .price(price)
                .stockQuantity(stockQuantity)
                .director(director)
                .actor(actor)
                .build();
    }
}