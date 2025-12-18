package org.example.project_jpa.repository.member;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class MemberSearchVo {
    private String name;
    private String email;
    private String city;
    private String street;
    private String zipCode;
    private Integer orderCountGoe; // >=
    private Integer orderCountLoe; // <=
}
