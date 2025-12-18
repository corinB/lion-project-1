package org.example.project_jpa.service;

import org.example.project_jpa.domain.Address;
import org.example.project_jpa.domain.Member;
import org.example.project_jpa.dto.common.AddressDto;
import org.example.project_jpa.dto.member.MemberCreateRequest;
import org.example.project_jpa.dto.member.MemberDetailResponse;
import org.example.project_jpa.dto.member.MemberResponse;
import org.example.project_jpa.enums.MemberRole;
import org.example.project_jpa.enums.OrderStatus;
import org.example.project_jpa.exception.member.MemberNotFoundException;
import org.example.project_jpa.repository.member.MemberRepository;
import org.example.project_jpa.repository.order.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("MemberService 유닛 테스트")
class MemberServiceTest {

    @InjectMocks
    private MemberService memberService;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private OrderRepository orderRepository;

    private Member member;
    private AddressDto addressDto;

    @BeforeEach
    void setUp() {
        // Given - 테스트 데이터 준비
        Address address = Address.builder()
                .city("서울")
                .street("강남대로")
                .zipCode("12345")
                .build();

        member = Member.builder()
                .id(1L)
                .name("홍길동")
                .email("hong@example.com")
                .password("password")
                .phone("010-1234-5678")
                .role(MemberRole.USER)
                .address(address)
                .build();

        addressDto = AddressDto.builder()
                .city("서울")
                .street("강남대로")
                .zipCode("12345")
                .build();
    }

    @Test
    @DisplayName("회원 등록 - 성공")
    void createMember_Success() {
        // Given
        MemberCreateRequest request = MemberCreateRequest.builder()
                .name("홍길동")
                .email("hong@example.com")
                .password("password")
                .phone("010-1234-5678")
                .role(MemberRole.USER)
                .address(addressDto)
                .build();

        given(memberRepository.existsByEmail(anyString())).willReturn(false);
        given(memberRepository.save(any(Member.class))).willReturn(member);

        // When
        Long memberId = memberService.createMember(request);

        // Then
        assertThat(memberId).isEqualTo(1L);
        verify(memberRepository).existsByEmail(request.getEmail());
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    @DisplayName("회원 등록 - 이메일 중복 예외")
    void createMember_DuplicateEmail() {
        // Given
        MemberCreateRequest request = MemberCreateRequest.builder()
                .name("홍길동")
                .email("hong@example.com")
                .password("password")
                .phone("010-1234-5678")
                .role(MemberRole.USER)
                .address(addressDto)
                .build();

        given(memberRepository.existsByEmail(request.getEmail())).willReturn(true);

        // When & Then
        assertThatThrownBy(() -> memberService.createMember(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("이미 존재하는 이메일입니다");

        verify(memberRepository).existsByEmail(request.getEmail());
    }

    @Test
    @DisplayName("회원 목록 조회 - 페이징 성공")
    void getMembers_Success() {
        // Given
        Address address1 = Address.builder()
                .city("서울")
                .street("강남대로")
                .zipCode("12345")
                .build();

        Address address2 = Address.builder()
                .city("부산")
                .street("해운대로")
                .zipCode("54321")
                .build();

        Address address3 = Address.builder()
                .city("대구")
                .street("동성로")
                .zipCode("67890")
                .build();

        Member member1 = Member.builder()
                .id(1L)
                .name("홍길동")
                .email("hong@example.com")
                .address(address1)
                .build();

        Member member2 = Member.builder()
                .id(2L)
                .name("김철수")
                .email("kim@example.com")
                .address(address2)
                .build();

        Member member3 = Member.builder()
                .id(3L)
                .name("이영희")
                .email("lee@example.com")
                .address(address3)
                .build();

        List<Member> members = Arrays.asList(member1, member2, member3);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Member> memberPage = new PageImpl<>(members, pageable, members.size());

        given(memberRepository.findAll(pageable)).willReturn(memberPage);

        // When
        Page<MemberResponse> result = memberService.getMembers(pageable);

        // Then
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getContent().get(0).getName()).isEqualTo("홍길동");
        assertThat(result.getContent().get(0).getEmail()).isEqualTo("hong@example.com");
        assertThat(result.getContent().get(1).getName()).isEqualTo("김철수");
        assertThat(result.getContent().get(2).getName()).isEqualTo("이영희");
        verify(memberRepository).findAll(pageable);
    }

    @Test
    @DisplayName("회원 상세 조회 - 성공")
    void getMemberDetail_Success() {
        // Given
        Long memberId = 1L;
        given(memberRepository.findById(memberId)).willReturn(Optional.of(member));
        given(orderRepository.countByMemberId(memberId)).willReturn(10);
        given(orderRepository.countByMemberIdAndStatus(memberId, OrderStatus.DELIVERED)).willReturn(7);
        given(orderRepository.countByMemberIdAndStatus(memberId, OrderStatus.CANCELLED)).willReturn(2);

        // When
        MemberDetailResponse result = memberService.getMemberDetail(memberId);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("홍길동");
        assertThat(result.getTotalOrderCount()).isEqualTo(10);
        assertThat(result.getCompletedOrderCount()).isEqualTo(7);
        assertThat(result.getCancelledOrderCount()).isEqualTo(2);

        verify(memberRepository).findById(memberId);
        verify(orderRepository).countByMemberId(memberId);
        verify(orderRepository).countByMemberIdAndStatus(memberId, OrderStatus.DELIVERED);
        verify(orderRepository).countByMemberIdAndStatus(memberId, OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("회원 상세 조회 - 존재하지 않는 회원 예외")
    void getMemberDetail_MemberNotFound() {
        // Given
        Long memberId = 999L;
        given(memberRepository.findById(memberId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> memberService.getMemberDetail(memberId))
                .isInstanceOf(MemberNotFoundException.class)
                .hasMessageContaining("회원을 찾을 수 없습니다");

        verify(memberRepository).findById(memberId);
    }
}
