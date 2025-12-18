package org.example.project_jpa.dto.member;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Member;
import org.example.project_jpa.dto.common.AddressDto;
import org.example.project_jpa.enums.MemberRole;

import java.time.LocalDateTime;

/**
 * 회원 조회 응답 DTO
 * 목록 조회 시 사용
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private MemberRole role;
    private AddressDto address;
    private LocalDateTime createdAt;

    /**
     * Entity → DTO 변환
     */
    public static MemberResponse fromEntity(Member member) {
        return MemberResponse.builder()
                .id(member.getId())
                .name(member.getName())
                .email(member.getEmail())
                .phone(member.getPhone())
                .role(member.getRole())
                .address(AddressDto.fromEntity(member.getAddress()))
                .createdAt(member.getCreatedAt())
                .build();
    }
}
