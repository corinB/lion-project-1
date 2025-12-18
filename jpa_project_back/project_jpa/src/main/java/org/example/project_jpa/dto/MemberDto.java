package org.example.project_jpa.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.*;
import org.example.project_jpa.domain.Address;


@NoArgsConstructor
@Getter
@Builder
public class MemberDto {
    private Long id;
    private String name;
    private Address address;
    private Integer orderCount;

    @QueryProjection
    public MemberDto(Long id, String name, Address address, Integer orderCount) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.orderCount = orderCount;
    }

}
