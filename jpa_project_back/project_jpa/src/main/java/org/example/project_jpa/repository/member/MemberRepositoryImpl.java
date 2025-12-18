package org.example.project_jpa.repository.member;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.QMember;
import org.example.project_jpa.dto.MemberDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.List;

@RequiredArgsConstructor
public class MemberRepositoryImpl implements IMemberDSL {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<MemberDto> search(MemberSearchVo vo, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        QMember member = QMember.member;

        if (vo.getName() != null) {
            builder.and(member.name.contains(vo.getName()));
        }
        if (vo.getEmail() != null) {
            builder.and(member.email.eq(vo.getEmail()));
        }
        if (vo.getCity() != null) {
            builder.and(member.address.city.contains(vo.getCity()));
        }
        if (vo.getStreet() != null) {
            builder.and(member.address.street.contains(vo.getStreet()));
        }
        if (vo.getZipCode() != null) {
            builder.and(member.address.zipCode.contains(vo.getZipCode()));
        }
        if (vo.getOrderCountGoe() != null) {
            builder.and(member.orders.size().goe(vo.getOrderCountGoe()));
        }
        if (vo.getOrderCountLoe() != null) {
            builder.and(member.orders.size().loe(vo.getOrderCountLoe()));
        }

        List<MemberDto> content = jpaQueryFactory.select(
                Projections.constructor(
                        MemberDto.class,
                        member.id,
                        member.name,
                        member.address,
                        member.orders.size()
                )
        )
                .from(member)
                .where(builder)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = jpaQueryFactory
                .select(member.count())
                .from(member)
                .where(builder);

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }
}