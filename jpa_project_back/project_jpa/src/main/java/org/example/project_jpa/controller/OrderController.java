package org.example.project_jpa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.dto.order.DeliveryStatusUpdateRequest;
import org.example.project_jpa.dto.order.OrderCreateRequest;
import org.example.project_jpa.dto.order.OrderDetailResponse;
import org.example.project_jpa.dto.order.OrderFromCartRequest;
import org.example.project_jpa.dto.order.OrderResponse;
import org.example.project_jpa.repository.order.OrderSearchVo;
import org.example.project_jpa.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Order", description = "주문 관리 API")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "주문 생성", description = "단일 또는 복수 상품을 직접 주문합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "주문 생성 성공"),
            @ApiResponse(responseCode = "400", description = "입력값 검증 실패"),
            @ApiResponse(responseCode = "404", description = "회원 또는 상품을 찾을 수 없음")
    })
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(
            @Valid @RequestBody OrderCreateRequest request) {

        Long orderId = orderService.createOrder(request);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", orderId);
        response.put("message", "주문이 성공적으로 생성되었습니다.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "장바구니 주문 생성", description = "장바구니에 담긴 상품으로 주문을 생성합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "장바구니 주문 생성 성공"),
            @ApiResponse(responseCode = "400", description = "입력값 검증 실패 또는 재고 부족"),
            @ApiResponse(responseCode = "404", description = "회원 또는 장바구니를 찾을 수 없음")
    })
    @PostMapping("/cart")
    public ResponseEntity<Map<String, Object>> createOrderFromCart(
            @Valid @RequestBody OrderFromCartRequest request) {

        Long orderId = orderService.createOrderFromCart(request);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", orderId);
        response.put("message", "장바구니 주문이 성공적으로 생성되었습니다.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "주문 목록 조회", description = "주문 목록을 페이징하여 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공")
    })
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getOrders(
            @Parameter(description = "페이징 정보 (기본값: page=0, size=20)")
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        Page<OrderResponse> orders = orderService.getOrders(pageable);

        return ResponseEntity.ok(orders);
    }

    @Operation(summary = "주문 검색", description = "조건에 맞는 주문을 검색합니다. (QueryDSL 동적 쿼리)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "검색 성공")
    })
    @GetMapping("/search")
    public ResponseEntity<Page<OrderResponse>> searchOrders(
            @Parameter(description = "검색 조건 (memberId, status 등)")
            @ModelAttribute OrderSearchVo searchVo,
            @Parameter(description = "페이징 정보")
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        Page<OrderResponse> orders = orderService.searchOrders(searchVo, pageable);

        return ResponseEntity.ok(orders);
    }

    @Operation(summary = "주문 상세 조회", description = "특정 주문의 상세 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "주문을 찾을 수 없음")
    })
    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailResponse> getOrderDetail(
            @Parameter(description = "주문 ID", required = true)
            @PathVariable("id") Long id) {

        OrderDetailResponse order = orderService.getOrderDetail(id);

        return ResponseEntity.ok(order);
    }

    @Operation(summary = "주문 취소", description = "주문을 취소하고 재고를 복구합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "주문 취소 성공"),
            @ApiResponse(responseCode = "400", description = "이미 배송 완료된 주문"),
            @ApiResponse(responseCode = "404", description = "주문을 찾을 수 없음")
    })
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(
            @Parameter(description = "주문 ID", required = true)
            @PathVariable("id") Long id) {

        orderService.cancelOrder(id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "주문이 성공적으로 취소되었습니다.");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "배송 상태 변경", description = "주문의 배송 상태를 변경합니다. (READY, DELIVERING, COMPLETED)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "배송 상태 변경 성공"),
            @ApiResponse(responseCode = "404", description = "주문을 찾을 수 없음")
    })
    @PatchMapping("/{id}/delivery")
    public ResponseEntity<Map<String, Object>> updateDeliveryStatus(
            @Parameter(description = "주문 ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody DeliveryStatusUpdateRequest request) {

        orderService.updateDeliveryStatus(id, request.getStatus());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "배송 상태가 성공적으로 변경되었습니다.");

        return ResponseEntity.ok(response);
    }
}
