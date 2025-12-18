package org.example.project_jpa.repository.order;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.QMember;
import org.example.project_jpa.domain.QOrder;
import org.example.project_jpa.dto.OrderDto;
import org.example.project_jpa.dto.QOrderDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.List;

@RequiredArgsConstructor
public class OrderRepositoryImpl implements IOrderDSL {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<OrderDto> search(OrderSearchVo vo, Pageable pageable) {
        QOrder order = QOrder.order;
        QMember member = QMember.member;

        BooleanBuilder builder = new BooleanBuilder();

        if (vo.getMemberId() != null) {
            builder.and(order.member.id.eq(vo.getMemberId()));
        }
        if (vo.getMemberName() != null) {
            builder.and(order.member.name.contains(vo.getMemberName()));
        }
        if (vo.getStatus() != null) {
            builder.and(order.status.eq(vo.getStatus()));
        }
        if (vo.getCreatedAfter() != null) {
            builder.and(order.createdAt.goe(vo.getCreatedAfter()));
        }
        if (vo.getCreatedBefore() != null) {
            builder.and(order.createdAt.loe(vo.getCreatedBefore()));
        }

        List<OrderDto> content = jpaQueryFactory
                .select(new QOrderDto(
                        order.id,
                        member.id,
                        member.name,
                        order.status,
                        order.createdAt
                ))
                .from(order)
                .join(order.member, member)
                .where(builder)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = jpaQueryFactory
                .select(order.count())
                .from(order)
                .join(order.member, member)
                .where(builder);

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }
}
