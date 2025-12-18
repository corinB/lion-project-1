package org.example.project_jpa.domain.items;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.project_jpa.domain.Item;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@DiscriminatorValue("BOOK")
@Table(name = "books")
public class Book extends Item {

    private String author;
    private String isbn;

    /**
     * 도서 생성 정적 팩토리 메서드
     *
     * @param name 도서명
     * @param price 가격
     * @param stockQuantity 재고 수량
     * @param author 저자
     * @param isbn ISBN
     * @return 생성된 Book 엔티티
     */
    public static Book createBook(String name, int price, int stockQuantity,
                                  String author, String isbn) {
        return Book.builder()
                .name(name)
                .price(price)
                .stockQuantity(stockQuantity)
                .author(author)
                .isbn(isbn)
                .build();
    }
}