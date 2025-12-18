package org.example.project_jpa.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;

@Getter
public class CategoryDto {
    private Long categoryId;
    private String name;
    private Integer itemCount;

    @QueryProjection
    public CategoryDto(Long categoryId, String name, Integer itemCount) {
        this.categoryId = categoryId;
        this.name = name;
        this.itemCount = itemCount;
    }
}