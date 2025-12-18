package org.example.project_jpa.service;

import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.Cart;
import org.example.project_jpa.domain.Item;
import org.example.project_jpa.domain.Member;
import org.example.project_jpa.dto.cart.CartAddRequest;
import org.example.project_jpa.dto.cart.CartResponse;
import org.example.project_jpa.exception.item.ItemNotFoundException;
import org.example.project_jpa.exception.member.MemberNotFoundException;
import org.example.project_jpa.repository.cart.CartRepository;
import org.example.project_jpa.repository.item.ItemRepository;
import org.example.project_jpa.repository.member.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartService {

    private final CartRepository cartRepository;
    private final MemberRepository memberRepository;
    private final ItemRepository itemRepository;

    /**
     * 장바구니 담기
     * 이미 담겨있는 상품이면 수량 증가, 없으면 새로 생성
     */
    @Transactional
    public Long addToCart(Long memberId, CartAddRequest request) {
        // 회원 조회
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        // 상품 조회
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new ItemNotFoundException("상품을 찾을 수 없습니다. ID: " + request.getItemId()));

        // 장바구니에 같은 상품이 있는지 확인
        Cart cart = cartRepository.findByMemberIdAndItemId(memberId, item.getId())
                .orElse(null);

        if (cart != null) {
            // 이미 있으면 수량 증가
            cart.addQuantity(request.getQuantity());
        } else {
            // 없으면 새로 생성
            cart = Cart.createCart(member, item, request.getQuantity());
            cartRepository.save(cart);
        }

        return cart.getId();
    }

    /**
     * 내 장바구니 조회
     */
    public List<CartResponse> getMyCart(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        // N+1 문제 해결을 위해 fetch join 사용한 repository 메서드 호출
        return cartRepository.findByMemberId(memberId).stream()
                .map(CartResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 장바구니 수량 변경
     */
    @Transactional
    public void updateCartItem(Long memberId, Long cartId, int quantity) {
        Cart cart = validateCartOwner(memberId, cartId);
        cart.updateQuantity(quantity);
    }

    /**
     * 장바구니 삭제
     */
    @Transactional
    public void removeCartItem(Long memberId, Long cartId) {
        Cart cart = validateCartOwner(memberId, cartId);
        cart.removeCart(); // 연관관계 끊기 (Optional but good practice)
        cartRepository.delete(cart);
    }

    // 장바구니 소유자 검증
    private Cart validateCartOwner(Long memberId, Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목을 찾을 수 없습니다."));

        if (!cart.getMember().getId().equals(memberId)) {
            throw new IllegalArgumentException("해당 장바구니 항목에 대한 접근 권한이 없습니다.");
        }
        return cart;
    }
}
