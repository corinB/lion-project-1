package org.example.project_jpa.repository.category;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.QCategory;
import org.example.project_jpa.dto.CategoryDto;
import org.example.project_jpa.dto.QCategoryDto;

import java.util.List;

@RequiredArgsConstructor
public class CategoryRepositoryImpl implements ICategoryDSL {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<CategoryDto> searchWithItemCount(String nameContains) {
        QCategory category = QCategory.category;

        BooleanBuilder builder = new BooleanBuilder();

        if (nameContains != null) {
            builder.and(category.name.contains(nameContains));
        }

        return jpaQueryFactory
                .select(new QCategoryDto(
                        category.id,
                        category.name,
                        category.categoryMaps.size()
                ))
                .from(category)
                .where(builder)
                .fetch();
    }
}