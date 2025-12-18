package org.example.project_jpa.repository.category;

import org.example.project_jpa.dto.CategoryDto;

import java.util.List;

public interface ICategoryDSL {
    List<CategoryDto> searchWithItemCount(String nameContains);
}