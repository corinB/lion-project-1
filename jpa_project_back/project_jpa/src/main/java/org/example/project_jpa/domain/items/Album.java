package org.example.project_jpa.domain.items;


import jakarta.persistence.DiscriminatorValue;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.project_jpa.domain.Item;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@DiscriminatorValue("ALBUM")
@Table(name = "albums")
public class Album extends Item {

    private String artist;
    private String etc;

    /**
     * 음반 생성 정적 팩토리 메서드
     *
     * @param name 음반명
     * @param price 가격
     * @param stockQuantity 재고 수량
     * @param artist 아티스트
     * @param etc 기타 정보
     * @return 생성된 Album 엔티티
     */
    public static Album createAlbum(String name, int price, int stockQuantity,
                                    String artist, String etc) {
        return Album.builder()
                .name(name)
                .price(price)
                .stockQuantity(stockQuantity)
                .artist(artist)
                .etc(etc)
                .build();
    }
}



