package org.example.project_jpa.service;

import org.example.project_jpa.domain.Item;
import org.example.project_jpa.domain.items.Album;
import org.example.project_jpa.domain.items.Book;
import org.example.project_jpa.domain.items.Movie;
import org.example.project_jpa.dto.item.*;
import org.example.project_jpa.exception.item.ItemNotFoundException;
import org.example.project_jpa.exception.item.NotEnoughStockException;
import org.example.project_jpa.repository.item.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("ItemService 유닛 테스트")
class ItemServiceTest {

    @InjectMocks
    private ItemService itemService;

    @Mock
    private ItemRepository itemRepository;

    private Book book;
    private Album album;
    private Movie movie;

    @BeforeEach
    void setUp() {
        // Given - 테스트 데이터 준비
        book = Book.builder()
                .id(1L)
                .name("JPA 프로그래밍")
                .price(30000)
                .stockQuantity(100)
                .author("김영한")
                .isbn("978-1234567890")
                .build();

        album = Album.builder()
                .id(2L)
                .name("The Best Album")
                .price(15000)
                .stockQuantity(50)
                .artist("Artist Name")
                .etc("Limited Edition")
                .build();

        movie = Movie.builder()
                .id(3L)
                .name("Great Movie")
                .price(20000)
                .stockQuantity(30)
                .director("Director Name")
                .actor("Actor Name")
                .build();
    }

    @Test
    @DisplayName("도서 등록 - 성공")
    void createBook_Success() {
        // Given
        BookCreateRequest request = BookCreateRequest.builder()
                .name("JPA 프로그래밍")
                .price(30000)
                .stockQuantity(100)
                .author("김영한")
                .isbn("978-1234567890")
                .build();

        given(itemRepository.save(any(Book.class))).willReturn(book);

        // When
        Long itemId = itemService.createBook(request);

        // Then
        assertThat(itemId).isEqualTo(1L);
        verify(itemRepository).save(any(Book.class));
    }

    @Test
    @DisplayName("음반 등록 - 성공")
    void createAlbum_Success() {
        // Given
        AlbumCreateRequest request = AlbumCreateRequest.builder()
                .name("The Best Album")
                .price(15000)
                .stockQuantity(50)
                .artist("Artist Name")
                .etc("Limited Edition")
                .build();

        given(itemRepository.save(any(Album.class))).willReturn(album);

        // When
        Long itemId = itemService.createAlbum(request);

        // Then
        assertThat(itemId).isEqualTo(2L);
        verify(itemRepository).save(any(Album.class));
    }

    @Test
    @DisplayName("영화 등록 - 성공")
    void createMovie_Success() {
        // Given
        MovieCreateRequest request = MovieCreateRequest.builder()
                .name("Great Movie")
                .price(20000)
                .stockQuantity(30)
                .director("Director Name")
                .actor("Actor Name")
                .build();

        given(itemRepository.save(any(Movie.class))).willReturn(movie);

        // When
        Long itemId = itemService.createMovie(request);

        // Then
        assertThat(itemId).isEqualTo(3L);
        verify(itemRepository).save(any(Movie.class));
    }

    @Test
    @DisplayName("상품 목록 조회 - 페이징 성공")
    void getItems_Success() {
        // Given
        List<Item> items = Arrays.asList(book, album, movie);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Item> itemPage = new PageImpl<>(items, pageable, items.size());

        given(itemRepository.findAll(pageable)).willReturn(itemPage);

        // When
        Page<ItemResponse> result = itemService.getItems(pageable);

        // Then
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getContent().get(0).getName()).isEqualTo("JPA 프로그래밍");
        verify(itemRepository).findAll(pageable);
    }

    @Test
    @DisplayName("상품 상세 조회 - 성공")
    void getItemDetail_Success() {
        // Given
        Long itemId = 1L;
        given(itemRepository.findById(itemId)).willReturn(Optional.of(book));

        // When
        ItemDetailResponse result = itemService.getItemDetail(itemId);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("JPA 프로그래밍");
        assertThat(result.getItemType()).isEqualTo("BOOK");
        assertThat(result.getDetails()).containsEntry("author", "김영한");
        assertThat(result.getDetails()).containsEntry("isbn", "978-1234567890");

        verify(itemRepository).findById(itemId);
    }

    @Test
    @DisplayName("상품 상세 조회 - 존재하지 않는 상품 예외")
    void getItemDetail_ItemNotFound() {
        // Given
        Long itemId = 999L;
        given(itemRepository.findById(itemId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> itemService.getItemDetail(itemId))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessageContaining("상품을 찾을 수 없습니다");

        verify(itemRepository).findById(itemId);
    }

    @Test
    @DisplayName("상품 수정 - 성공")
    void updateItem_Success() {
        // Given
        Long itemId = 1L;
        ItemUpdateRequest request = ItemUpdateRequest.builder()
                .name("JPA 프로그래밍 개정판")
                .price(35000)
                .stockQuantity(150)
                .build();

        given(itemRepository.findById(itemId)).willReturn(Optional.of(book));

        // When
        itemService.updateItem(itemId, request);

        // Then
        assertThat(book.getName()).isEqualTo("JPA 프로그래밍 개정판");
        assertThat(book.getPrice()).isEqualTo(35000);
        assertThat(book.getStockQuantity()).isEqualTo(150);

        verify(itemRepository).findById(itemId);
    }

    @Test
    @DisplayName("상품 삭제 - 성공")
    void deleteItem_Success() {
        // Given
        Long itemId = 1L;
        given(itemRepository.findById(itemId)).willReturn(Optional.of(book));

        // When
        itemService.deleteItem(itemId);

        // Then
        verify(itemRepository).findById(itemId);
        verify(itemRepository).delete(book);
    }

    @Test
    @DisplayName("재고 증가 - 성공")
    void addStock_Success() {
        // Given
        Long itemId = 1L;
        int quantity = 50;
        given(itemRepository.findById(itemId)).willReturn(Optional.of(book));

        int originalStock = book.getStockQuantity();

        // When
        itemService.addStock(itemId, quantity);

        // Then
        assertThat(book.getStockQuantity()).isEqualTo(originalStock + quantity);
        verify(itemRepository).findById(itemId);
    }

    @Test
    @DisplayName("재고 감소 - 성공")
    void removeStock_Success() {
        // Given
        Long itemId = 1L;
        int quantity = 30;
        given(itemRepository.findById(itemId)).willReturn(Optional.of(book));

        int originalStock = book.getStockQuantity();

        // When
        itemService.removeStock(itemId, quantity);

        // Then
        assertThat(book.getStockQuantity()).isEqualTo(originalStock - quantity);
        verify(itemRepository).findById(itemId);
    }

    @Test
    @DisplayName("재고 감소 - 재고 부족 예외")
    void removeStock_NotEnoughStock() {
        // Given
        Long itemId = 1L;
        int quantity = 200; // 재고(100)보다 많은 수량
        given(itemRepository.findById(itemId)).willReturn(Optional.of(book));

        // When & Then
        assertThatThrownBy(() -> itemService.removeStock(itemId, quantity))
                .isInstanceOf(NotEnoughStockException.class)
                .hasMessageContaining("재고가 부족합니다");

        verify(itemRepository).findById(itemId);
    }
}
