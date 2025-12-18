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
 * 회원 상세 조회 응답 DTO
 * 주문 통계 포함
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDetailResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private MemberRole role;
    private AddressDto address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 주문 통계
    private int totalOrderCount;  // 전체 주문 수
    private int completedOrderCount;  // 완료된 주문 수
    private int cancelledOrderCount;  // 취소된 주문 수

    /**
     * Entity → DTO 변환
     * 주문 통계는 Service에서 계산 후 설정
     */
    public static MemberDetailResponse fromEntity(Member member,
                                                   int totalOrderCount,
                                                   int completedOrderCount,
                                                   int cancelledOrderCount) {
        return MemberDetailResponse.builder()
                .id(member.getId())
                .name(member.getName())
                .email(member.getEmail())
                .phone(member.getPhone())
                .role(member.getRole())
                .address(AddressDto.fromEntity(member.getAddress()))
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .totalOrderCount(totalOrderCount)
                .completedOrderCount(completedOrderCount)
                .cancelledOrderCount(cancelledOrderCount)
                .build();
    }
}
