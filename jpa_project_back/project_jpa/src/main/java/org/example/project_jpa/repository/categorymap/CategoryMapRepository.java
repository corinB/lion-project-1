package org.example.project_jpa.repository.categorymap;

import org.example.project_jpa.domain.CategoryMap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryMapRepository extends JpaRepository<CategoryMap, Long> {
    List<CategoryMap> findByCategoryId(Long categoryId);
    List<CategoryMap> findByItemId(Long itemId);
    Optional<CategoryMap> findByCategoryIdAndItemId(Long categoryId, Long itemId);
}