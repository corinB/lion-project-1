package org.example.project_jpa.repository.category;

import org.example.project_jpa.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long>, ICategoryDSL {
    Optional<Category> findByName(String name);
    Optional<Category> findFirstByNameContaining(String name);
}