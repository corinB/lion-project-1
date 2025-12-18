package org.example.project_jpa.repository.item;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.QItem;
import org.example.project_jpa.domain.items.Album;
import org.example.project_jpa.domain.items.Book;
import org.example.project_jpa.domain.items.Movie;
import org.example.project_jpa.dto.ItemDto;
import org.example.project_jpa.dto.QItemDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.List;

@RequiredArgsConstructor
public class ItemRepositoryImpl implements IItemDSL {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<ItemDto> search(ItemSearchVo vo, Pageable pageable) {
        QItem item = QItem.item;

        BooleanBuilder builder = new BooleanBuilder();

        if (vo.getNameContains() != null) {
            builder.and(item.name.contains(vo.getNameContains()));
        }
        if (vo.getPriceGoe() != null) {
            builder.and(item.price.goe(vo.getPriceGoe()));
        }
        if (vo.getPriceLoe() != null) {
            builder.and(item.price.loe(vo.getPriceLoe()));
        }
        if (vo.getStockGoe() != null) {
            builder.and(item.stockQuantity.goe(vo.getStockGoe()));
        }

        // Category 필터링
        if (vo.getCategoryId() != null) {
            builder.and(item.categoryMaps.any().category.id.eq(vo.getCategoryId()));
        }
        if (vo.getCategoryName() != null) {
            builder.and(item.categoryMaps.any().category.name.contains(vo.getCategoryName()));
        }

        List<ItemDto> content = jpaQueryFactory
                .select(new QItemDto(
                        item.id,
                        item.name,
                        item.price,
                        item.stockQuantity,
                        new CaseBuilder()
                                .when(item.instanceOf(Book.class)).then("BOOK")
                                .when(item.instanceOf(Album.class)).then("ALBUM")
                                .when(item.instanceOf(Movie.class)).then("MOVIE")
                                .otherwise("ITEM")
                ))
                .from(item)
                .where(builder)
                .distinct()
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = jpaQueryFactory
                .select(item.count())
                .from(item)
                .where(builder)
                .distinct();

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }
}
