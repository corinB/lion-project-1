package org.example.project_jpa.service;

import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.Category;
import org.example.project_jpa.dto.category.CategoryCreateRequest;
import org.example.project_jpa.dto.category.CategoryDetailResponse;
import org.example.project_jpa.dto.category.CategoryResponse;
import org.example.project_jpa.dto.category.CategoryUpdateRequest;
import org.example.project_jpa.exception.category.CategoryNotFoundException;
import org.example.project_jpa.repository.category.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 카테고리 서비스
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * 카테고리 등록
     */
    @Transactional
    public Long createCategory(CategoryCreateRequest request) {
        Category category = request.toEntity();
        Category savedCategory = categoryRepository.save(category);
        return savedCategory.getId();
    }

    /**
     * 카테고리 목록 조회 (페이징)
     */
    public Page<CategoryResponse> getCategories(Pageable pageable) {
        Page<Category> categories = categoryRepository.findAll(pageable);
        return categories.map(CategoryResponse::fromEntity);
    }

    /**
     * 카테고리 전체 조회 (페이징 없음)
     */
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 카테고리 상세 조회 (상품 목록 포함)
     */
    public CategoryDetailResponse getCategoryDetail(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        return CategoryDetailResponse.fromEntity(category);
    }

    /**
     * 카테고리 수정
     */
    @Transactional
    public void updateCategory(Long id, CategoryUpdateRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        // Dirty Checking을 통한 업데이트
        category.setName(request.getName());
    }

    /**
     * 카테고리 삭제
     */
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        categoryRepository.delete(category);
    }

    /**
     * 카테고리 이름으로 조회 (포함 검색)
     */
    public CategoryResponse getCategoryByName(String name) {
        Category category = categoryRepository.findFirstByNameContaining(name)
                .orElseThrow(() -> new CategoryNotFoundException("카테고리를 찾을 수 없습니다. 이름: " + name));

        return CategoryResponse.fromEntity(category);
    }
}