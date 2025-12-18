package org.example.project_jpa.dto.item;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.example.project_jpa.domain.items.Book;

/**
 * 도서 등록 요청 DTO
 */
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BookCreateRequest extends ItemCreateRequest {

    @NotBlank(message = "저자는 필수입니다")
    private String author;

    @NotBlank(message = "ISBN은 필수입니다")
    private String isbn;

    /**
     * DTO → Entity 변환
     */
    public Book toEntity() {
        return Book.createBook(
                getName(),
                getPrice(),
                getStockQuantity(),
                author,
                isbn
        );
    }
}
