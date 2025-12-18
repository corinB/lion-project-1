package org.example.project_jpa.service;

import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.Category;
import org.example.project_jpa.domain.CategoryMap;
import org.example.project_jpa.domain.Item;
import org.example.project_jpa.domain.items.Album;
import org.example.project_jpa.domain.items.Book;
import org.example.project_jpa.domain.items.Movie;
import org.example.project_jpa.dto.item.*;
import org.example.project_jpa.exception.category.CategoryNotFoundException;
import org.example.project_jpa.exception.item.ItemNotFoundException;
import org.example.project_jpa.repository.category.CategoryRepository;
import org.example.project_jpa.repository.categorymap.CategoryMapRepository;
import org.example.project_jpa.repository.item.ItemRepository;
import org.example.project_jpa.repository.item.ItemSearchVo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 상품 서비스
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryMapRepository categoryMapRepository;

    /**
     * 도서 등록
     */
    @Transactional
    public Long createBook(BookCreateRequest request) {
        Book book = request.toEntity();
        Book savedBook = itemRepository.save(book);
        return savedBook.getId();
    }

    /**
     * 음반 등록
     */
    @Transactional
    public Long createAlbum(AlbumCreateRequest request) {
        Album album = request.toEntity();
        Album savedAlbum = itemRepository.save(album);
        return savedAlbum.getId();
    }

    /**
     * 영화 등록
     */
    @Transactional
    public Long createMovie(MovieCreateRequest request) {
        Movie movie = request.toEntity();
        Movie savedMovie = itemRepository.save(movie);
        return savedMovie.getId();
    }

    /**
     * 상품 목록 조회 (페이징)
     */
    public Page<ItemResponse> getItems(Pageable pageable) {
        return itemRepository.findAll(pageable)
                .map(ItemResponse::fromEntity);
    }

    /**
     * 상품 검색 (QueryDSL 동적 쿼리)
     */
    public Page<ItemResponse> searchItems(ItemSearchVo searchVo, Pageable pageable) {
        // QueryDSL을 통한 동적 검색 (ItemRepositoryImpl 사용)
        return itemRepository.search(searchVo, pageable)
                .map(dto -> ItemResponse.builder()
                        .id(dto.getItemId())
                        .name(dto.getName())
                        .price(dto.getPrice())
                        .stockQuantity(dto.getStockQuantity())
                        .itemType(dto.getItemType())
                        .build());
    }

    /**
     * 상품 상세 조회
     */
    public ItemDetailResponse getItemDetail(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        return ItemDetailResponse.fromEntity(item);
    }

    /**
     * 상품 수정
     */
    @Transactional
    public void updateItem(Long itemId, ItemUpdateRequest request) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        // 변경 감지(Dirty Checking)를 통한 업데이트
        item.setName(request.getName());
        item.setPrice(request.getPrice());
        item.setStockQuantity(request.getStockQuantity());
    }

    /**
     * 상품 삭제 (실제 삭제)
     */
    @Transactional
    public void deleteItem(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        itemRepository.delete(item);
    }

    /**
     * 재고 증가
     */
    @Transactional
    public void addStock(Long itemId, int quantity) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        item.addStock(quantity);
    }

    /**
     * 재고 감소
     */
    @Transactional
    public void removeStock(Long itemId, int quantity) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        item.removeStock(quantity); // NotEnoughStockException 발생 가능
    }

    /**
     * 상품에 카테고리 추가
     */
    @Transactional
    public void addCategoryToItem(Long itemId, Long categoryId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        // 이미 연결되어 있는지 확인
        boolean alreadyExists = categoryMapRepository.findByCategoryIdAndItemId(categoryId, itemId)
                .isPresent();

        if (alreadyExists) {
            throw new IllegalStateException("이미 해당 카테고리가 상품에 추가되어 있습니다.");
        }

        // CategoryMap 생성 및 연결
        CategoryMap categoryMap = CategoryMap.builder()
                .category(category)
                .item(item)
                .build();

        // 양방향 연관관계 설정
        item.addCategoryMap(categoryMap);
        category.addCategoryMap(categoryMap);

        categoryMapRepository.save(categoryMap);
    }

    /**
     * 상품에서 카테고리 제거
     */
    @Transactional
    public void removeCategoryFromItem(Long itemId, Long categoryId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        // CategoryMap 조회
        CategoryMap categoryMap = categoryMapRepository.findByCategoryIdAndItemId(categoryId, itemId)
                .orElseThrow(() -> new IllegalArgumentException("해당 상품에 이 카테고리가 연결되어 있지 않습니다."));

        // 양방향 연관관계 제거
        item.getCategoryMaps().remove(categoryMap);
        category.getCategoryMaps().remove(categoryMap);

        categoryMapRepository.delete(categoryMap);
    }

    /**
     * 카테고리별 상품 조회
     */
    public List<ItemResponse> getItemsByCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        return category.getCategoryMaps().stream()
                .map(categoryMap -> ItemResponse.fromEntity(categoryMap.getItem()))
                .collect(Collectors.toList());
    }
}
