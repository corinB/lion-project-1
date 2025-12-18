package org.example.project_jpa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.dto.cart.CartAddRequest;
import org.example.project_jpa.dto.cart.CartResponse;
import org.example.project_jpa.dto.cart.CartUpdateRequest;
import org.example.project_jpa.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Cart", description = "장바구니 관리 API")
@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "장바구니 담기", description = "상품을 장바구니에 추가합니다. 이미 담긴 상품은 수량이 증가합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "장바구니 담기 성공"),
            @ApiResponse(responseCode = "400", description = "입력값 검증 실패"),
            @ApiResponse(responseCode = "404", description = "회원 또는 상품을 찾을 수 없음")
    })
    @PostMapping("/{memberId}")
    public ResponseEntity<Map<String, Object>> addToCart(
            @Parameter(description = "회원 ID", required = true)
            @PathVariable("memberId") Long memberId,
            @Valid @RequestBody CartAddRequest request) {

        Long cartId = cartService.addToCart(memberId, request);

        Map<String, Object> response = new HashMap<>();
        response.put("cartId", cartId);
        response.put("message", "장바구니에 담았습니다.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "내 장바구니 조회", description = "특정 회원의 장바구니 목록을 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없음")
    })
    @GetMapping("/{memberId}")
    public ResponseEntity<List<CartResponse>> getMyCart(
            @Parameter(description = "회원 ID", required = true)
            @PathVariable("memberId") Long memberId) {

        List<CartResponse> cartList = cartService.getMyCart(memberId);

        return ResponseEntity.ok(cartList);
    }

    @Operation(summary = "장바구니 수량 수정", description = "장바구니 상품의 수량을 수정합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "수량 수정 성공"),
            @ApiResponse(responseCode = "400", description = "입력값 검증 실패"),
            @ApiResponse(responseCode = "404", description = "장바구니를 찾을 수 없음")
    })
    @PutMapping("/{memberId}/{cartId}")
    public ResponseEntity<Map<String, Object>> updateCartItem(
            @Parameter(description = "회원 ID", required = true)
            @PathVariable("memberId") Long memberId,
            @Parameter(description = "장바구니 ID", required = true)
            @PathVariable("cartId") Long cartId,
            @Valid @RequestBody CartUpdateRequest request) {

        cartService.updateCartItem(memberId, cartId, request.getQuantity());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "장바구니 수량이 변경되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "장바구니 삭제", description = "장바구니에서 특정 상품을 삭제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "삭제 성공"),
            @ApiResponse(responseCode = "404", description = "장바구니를 찾을 수 없음")
    })
    @DeleteMapping("/{memberId}/{cartId}")
    public ResponseEntity<Map<String, Object>> removeCartItem(
            @Parameter(description = "회원 ID", required = true)
            @PathVariable("memberId") Long memberId,
            @Parameter(description = "장바구니 ID", required = true)
            @PathVariable("cartId") Long cartId) {

        cartService.removeCartItem(memberId, cartId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "장바구니에서 삭제되었습니다.");

        return ResponseEntity.ok(response);
    }
}
