package org.example.project_jpa.service;

import org.example.project_jpa.domain.Cart;
import org.example.project_jpa.domain.Item;
import org.example.project_jpa.domain.Member;
import org.example.project_jpa.dto.cart.CartAddRequest;
import org.example.project_jpa.dto.cart.CartResponse;
import org.example.project_jpa.enums.ItemType;
import org.example.project_jpa.repository.cart.CartRepository;
import org.example.project_jpa.repository.item.ItemRepository;
import org.example.project_jpa.repository.member.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartService 유닛 테스트")
class CartServiceTest {

    @InjectMocks
    private CartService cartService;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private ItemRepository itemRepository;

    @Test
    @DisplayName("장바구니 담기 - 신규 생성")
    void addToCart_Success_New() {
        // Given
        Long memberId = 1L;
        Long itemId = 10L;
        CartAddRequest request = CartAddRequest.builder()
                .itemId(itemId)
                .quantity(2)
                .build();

        Member member = Member.builder().id(memberId).build();
        Item item = Item.builder().id(itemId).price(10000).build();
        Cart cart = Cart.builder().id(100L).member(member).item(item).quantity(2).build();

        given(memberRepository.findById(memberId)).willReturn(Optional.of(member));
        given(itemRepository.findById(itemId)).willReturn(Optional.of(item));
        given(cartRepository.findByMemberIdAndItemId(memberId, itemId)).willReturn(Optional.empty());
        given(cartRepository.save(any(Cart.class))).willReturn(cart);

        // When
        Long cartId = cartService.addToCart(memberId, request);

        // Then
        assertThat(cartId).isEqualTo(100L);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    @DisplayName("장바구니 담기 - 기존 항목 수량 증가")
    void addToCart_Success_AddQuantity() {
        // Given
        Long memberId = 1L;
        Long itemId = 10L;
        CartAddRequest request = CartAddRequest.builder()
                .itemId(itemId)
                .quantity(3)
                .build();

        Member member = Member.builder().id(memberId).build();
        Item item = Item.builder().id(itemId).price(10000).build();
        Cart existingCart = Cart.builder().id(100L).member(member).item(item).quantity(2).build();

        given(memberRepository.findById(memberId)).willReturn(Optional.of(member));
        given(itemRepository.findById(itemId)).willReturn(Optional.of(item));
        given(cartRepository.findByMemberIdAndItemId(memberId, itemId)).willReturn(Optional.of(existingCart));

        // When
        Long cartId = cartService.addToCart(memberId, request);

        // Then
        assertThat(cartId).isEqualTo(100L);
        assertThat(existingCart.getQuantity()).isEqualTo(5); // 2 + 3 = 5
    }

    @Test
    @DisplayName("장바구니 조회 - 성공")
    void getMyCart_Success() {
        // Given
        Long memberId = 1L;
        Member member = Member.builder().id(memberId).build();
        Item item = Item.builder().id(10L).name("Test Item").price(10000).build();
        Cart cart = Cart.builder().id(100L).member(member).item(item).quantity(2).build();

        given(memberRepository.findById(memberId)).willReturn(Optional.of(member));
        given(cartRepository.findByMemberId(memberId)).willReturn(Arrays.asList(cart));

        // When
        List<CartResponse> responses = cartService.getMyCart(memberId);

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getItemName()).isEqualTo("Test Item");
        assertThat(responses.get(0).getTotalPrice()).isEqualTo(20000);
    }

    @Test
    @DisplayName("장바구니 수정 - 성공")
    void updateCartItem_Success() {
        // Given
        Long memberId = 1L;
        Long cartId = 100L;
        Member member = Member.builder().id(memberId).build();
        Cart cart = Cart.builder().id(cartId).member(member).quantity(2).build();

        given(cartRepository.findById(cartId)).willReturn(Optional.of(cart));

        // When
        cartService.updateCartItem(memberId, cartId, 5);

        // Then
        assertThat(cart.getQuantity()).isEqualTo(5);
    }

    @Test
    @DisplayName("장바구니 수정 - 권한 없음 실패")
    void updateCartItem_Fail_Ownership() {
        // Given
        Long memberId = 1L;
        Long otherMemberId = 2L;
        Long cartId = 100L;
        Member otherMember = Member.builder().id(otherMemberId).build();
        Cart cart = Cart.builder().id(cartId).member(otherMember).quantity(2).build();

        given(cartRepository.findById(cartId)).willReturn(Optional.of(cart));

        // When & Then
        assertThatThrownBy(() -> cartService.updateCartItem(memberId, cartId, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("권한이 없습니다");
    }

    @Test
    @DisplayName("장바구니 삭제 - 성공")
    void removeCartItem_Success() {
        // Given
        Long memberId = 1L;
        Long cartId = 100L;
        Member member = Member.builder().id(memberId).build(); // ArrayList 초기화를 위해 빌더 사용 주의. 여기선 연관관계 메서드 사용 안하므로 OK.
        
        // Mocking Cart with Member that supports removeCart (which calls member.removeCart)
        // 하지만 단위 테스트에서는 Member의 cart 리스트가 초기화되어 있어야 remove 동작이 안전함.
        // 여기서는 Repository delete 호출 여부만 검증.
        
        Cart cart = Cart.builder().id(cartId).member(member).build();

        given(cartRepository.findById(cartId)).willReturn(Optional.of(cart));

        // When
        cartService.removeCartItem(memberId, cartId);

        // Then
        verify(cartRepository).delete(cart);
    }
}
