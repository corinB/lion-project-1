package org.example.project_jpa.service;

import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.Member;
import org.example.project_jpa.dto.member.MemberCreateRequest;
import org.example.project_jpa.dto.member.MemberDetailResponse;
import org.example.project_jpa.dto.member.MemberResponse;
import org.example.project_jpa.enums.OrderStatus;
import org.example.project_jpa.exception.member.MemberNotFoundException;
import org.example.project_jpa.repository.member.MemberRepository;
import org.example.project_jpa.repository.member.MemberSearchVo;
import org.example.project_jpa.repository.order.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원 서비스
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final OrderRepository orderRepository;

    /**
     * 회원 등록
     */
    @Transactional
    public Long createMember(MemberCreateRequest request) {
        // 중복 회원 검증 (이메일)
        validateDuplicateMember(request.getEmail());

        // DTO → Entity 변환
        Member member = request.toEntity();

        // 회원 저장
        Member savedMember = memberRepository.save(member);

        return savedMember.getId();
    }

    private void validateDuplicateMember(String email) {
        if (memberRepository.existsByEmail(email)) {
            throw new IllegalStateException("이미 존재하는 이메일입니다: " + email);
        }
    }

    /**
     * 로그인 (단순 문자열 비교)
     */
    public MemberResponse simpleLogin(String email, String password) {
        Member member = memberRepository.findAll().stream()
                .filter(m -> m.getEmail().equals(email))
                .findFirst()
                .orElseThrow(() -> new MemberNotFoundException(0L));

        if (!member.getPassword().equals(password)) {
            throw new IllegalStateException("비밀번호가 일치하지 않습니다.");
        }

        return MemberResponse.fromEntity(member);
    }

    /**
     * 회원 목록 조회 (페이징)
     */
    public Page<MemberResponse> getMembers(Pageable pageable) {
        return memberRepository.findAll(pageable)
                .map(MemberResponse::fromEntity);
    }

    /**
     * 회원 검색 (QueryDSL 동적 쿼리) - 페이징 적용
     */
    public Page<MemberResponse> searchMembers(MemberSearchVo searchVo, Pageable pageable) {
        // MemberDto -> MemberResponse 변환 (구조가 비슷하므로 필드 매핑)
        return memberRepository.search(searchVo, pageable)
                .map(dto -> MemberResponse.builder()
                        .id(dto.getId())
                        .name(dto.getName())
                        .address(org.example.project_jpa.dto.common.AddressDto.fromEntity(dto.getAddress()))
                        .build());
    }

    /**
     * 회원 상세 조회 (주문 통계 포함)
     */
    public MemberDetailResponse getMemberDetail(Long memberId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        int totalOrderCount = orderRepository.countByMemberId(memberId);
        int completedOrderCount = orderRepository.countByMemberIdAndStatus(memberId, OrderStatus.DELIVERED);
        int cancelledOrderCount = orderRepository.countByMemberIdAndStatus(memberId, OrderStatus.CANCELLED);

        return MemberDetailResponse.fromEntity(
                member,
                totalOrderCount,
                completedOrderCount,
                cancelledOrderCount
        );
    }
}