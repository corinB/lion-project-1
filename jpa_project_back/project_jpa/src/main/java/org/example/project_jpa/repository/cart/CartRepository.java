package org.example.project_jpa.repository.cart;

import org.example.project_jpa.domain.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // 회원 ID와 상품 ID로 장바구니 조회 (이미 담겨있는지 확인용)
    Optional<Cart> findByMemberIdAndItemId(Long memberId, Long itemId);

    // 회원의 장바구니 목록 조회 (N+1 방지를 위해 Fetch Join 사용)
    @Query("select c from Cart c join fetch c.item where c.member.id = :memberId")
    List<Cart> findByMemberId(@Param("memberId") Long memberId);

    // 회원의 장바구니 전체 삭제 (주문 완료 후 등)
    void deleteByMemberId(Long memberId);
}