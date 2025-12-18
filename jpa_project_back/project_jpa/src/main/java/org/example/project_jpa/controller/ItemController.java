package org.example.project_jpa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.dto.item.*;
import org.example.project_jpa.repository.item.ItemSearchVo;
import org.example.project_jpa.service.ItemService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Item", description = "상품 관리 API")
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @Operation(summary = "도서 등록", description = "새로운 도서 상품을 등록합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "도서 등록 성공"),
            @ApiResponse(responseCode = "400", description = "입력값 검증 실패")
    })
    @PostMapping("/books")
    public ResponseEntity<Map<String, Object>> createBook(
            @Valid @RequestBody BookCreateRequest request) {

        Long itemId = itemService.createBook(request);

        Map<String, Object> response = new HashMap<>();
        response.put("itemId", itemId);
        response.put("message", "도서가 성공적으로 등록되었습니다.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "음반 등록")
    @PostMapping("/albums")
    public ResponseEntity<Map<String, Object>> createAlbum(
            @Valid @RequestBody AlbumCreateRequest request) {

        Long itemId = itemService.createAlbum(request);

        Map<String, Object> response = new HashMap<>();
        response.put("itemId", itemId);
        response.put("message", "음반이 성공적으로 등록되었습니다.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "영화 등록")
    @PostMapping("/movies")
    public ResponseEntity<Map<String, Object>> createMovie(
            @Valid @RequestBody MovieCreateRequest request) {

        Long itemId = itemService.createMovie(request);

        Map<String, Object> response = new HashMap<>();
        response.put("itemId", itemId);
        response.put("message", "영화가 성공적으로 등록되었습니다.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "상품 목록 조회")
    @GetMapping
    public ResponseEntity<Page<ItemResponse>> getItems(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        Page<ItemResponse> items = itemService.getItems(pageable);

        return ResponseEntity.ok(items);
    }

    @Operation(summary = "상품 검색")
    @GetMapping("/search")
    public ResponseEntity<Page<ItemResponse>> searchItems(
            @ModelAttribute ItemSearchVo searchVo,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        Page<ItemResponse> items = itemService.searchItems(searchVo, pageable);

        return ResponseEntity.ok(items);
    }

    @Operation(summary = "상품 상세 조회")
    @GetMapping("/{id}")
    public ResponseEntity<ItemDetailResponse> getItemDetail(
            @PathVariable("id") Long id) {

        ItemDetailResponse item = itemService.getItemDetail(id);

        return ResponseEntity.ok(item);
    }

    @Operation(summary = "상품 수정")
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateItem(
            @PathVariable("id") Long id,
            @Valid @RequestBody ItemUpdateRequest request) {

        itemService.updateItem(id, request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "상품이 성공적으로 수정되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "상품 삭제")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteItem(
            @PathVariable("id") Long id) {

        itemService.deleteItem(id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "상품이 성공적으로 삭제되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "재고 증가")
    @PostMapping("/{id}/stock/add")
    public ResponseEntity<Map<String, Object>> addStock(
            @PathVariable("id") Long id,
            @RequestParam("quantity") int quantity) {

        itemService.addStock(id, quantity);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "재고가 성공적으로 증가되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "재고 감소")
    @PostMapping("/{id}/stock/remove")
    public ResponseEntity<Map<String, Object>> removeStock(
            @PathVariable("id") Long id,
            @RequestParam("quantity") int quantity) {

        itemService.removeStock(id, quantity);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "재고가 성공적으로 감소되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "상품에 카테고리 추가")
    @PostMapping("/{itemId}/categories/{categoryId}")
    public ResponseEntity<Map<String, Object>> addCategoryToItem(
            @PathVariable("itemId") Long itemId,
            @PathVariable("categoryId") Long categoryId) {

        itemService.addCategoryToItem(itemId, categoryId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "카테고리가 상품에 성공적으로 추가되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "상품에서 카테고리 제거")
    @DeleteMapping("/{itemId}/categories/{categoryId}")
    public ResponseEntity<Map<String, Object>> removeCategoryFromItem(
            @PathVariable("itemId") Long itemId,
            @PathVariable("categoryId") Long categoryId) {

        itemService.removeCategoryFromItem(itemId, categoryId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "카테고리가 상품에서 성공적으로 제거되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "카테고리별 상품 조회")
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ItemResponse>> getItemsByCategory(
            @PathVariable("categoryId") Long categoryId) {

        List<ItemResponse> items = itemService.getItemsByCategory(categoryId);

        return ResponseEntity.ok(items);
    }
}
