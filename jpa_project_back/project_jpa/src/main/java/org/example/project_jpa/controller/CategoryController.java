package org.example.project_jpa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.dto.category.CategoryCreateRequest;
import org.example.project_jpa.dto.category.CategoryDetailResponse;
import org.example.project_jpa.dto.category.CategoryResponse;
import org.example.project_jpa.dto.category.CategoryUpdateRequest;
import org.example.project_jpa.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Category", description = "카테고리 관리 API")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "카테고리 등록", description = "새로운 카테고리를 등록합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "카테고리 등록 성공"),
            @ApiResponse(responseCode = "400", description = "입력값 검증 실패")
    })
    @PostMapping
    public ResponseEntity<Map<String, Object>> createCategory(
            @Valid @RequestBody CategoryCreateRequest request) {

        Long categoryId = categoryService.createCategory(request);

        Map<String, Object> response = new HashMap<>();
        response.put("categoryId", categoryId);
        response.put("message", "카테고리가 성공적으로 등록되었습니다.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "카테고리 목록 조회", description = "카테고리 목록을 페이징하여 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공")
    })
    @GetMapping
    public ResponseEntity<Page<CategoryResponse>> getCategories(
            @Parameter(description = "페이징 정보 (기본값: page=0, size=20)")
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        Page<CategoryResponse> categories = categoryService.getCategories(pageable);

        return ResponseEntity.ok(categories);
    }

    @Operation(summary = "카테고리 전체 조회", description = "모든 카테고리를 페이징 없이 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공")
    })
    @GetMapping("/all")
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @Operation(summary = "카테고리 상세 조회", description = "특정 카테고리의 상세 정보와 포함된 상품 목록을 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "카테고리를 찾을 수 없음")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDetailResponse> getCategoryDetail(
            @Parameter(description = "카테고리 ID", required = true)
            @PathVariable("id") Long id) {

        CategoryDetailResponse category = categoryService.getCategoryDetail(id);

        return ResponseEntity.ok(category);
    }

    @Operation(summary = "카테고리 이름 검색", description = "카테고리 이름으로 특정 카테고리를 검색합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "검색 성공"),
            @ApiResponse(responseCode = "404", description = "카테고리를 찾을 수 없음")
    })
    @GetMapping("/search")
    public ResponseEntity<CategoryResponse> getCategoryByName(
            @Parameter(description = "카테고리 이름", required = true)
            @RequestParam("name") String name) {

        CategoryResponse category = categoryService.getCategoryByName(name);

        return ResponseEntity.ok(category);
    }

    @Operation(summary = "카테고리 수정", description = "카테고리 정보를 수정합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "수정 성공"),
            @ApiResponse(responseCode = "404", description = "카테고리를 찾을 수 없음")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateCategory(
            @Parameter(description = "카테고리 ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody CategoryUpdateRequest request) {

        categoryService.updateCategory(id, request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "카테고리가 성공적으로 수정되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "카테고리 삭제", description = "카테고리를 삭제합니다. (연관된 상품 관계도 함께 삭제)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "삭제 성공"),
            @ApiResponse(responseCode = "404", description = "카테고리를 찾을 수 없음")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteCategory(
            @Parameter(description = "카테고리 ID", required = true)
            @PathVariable("id") Long id) {

        categoryService.deleteCategory(id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "카테고리가 성공적으로 삭제되었습니다.");

        return ResponseEntity.ok(response);
    }
}
