package org.example.project_jpa.service;

import lombok.RequiredArgsConstructor;
import org.example.project_jpa.domain.*;
import org.example.project_jpa.dto.order.*;
import org.example.project_jpa.enums.DeliveryStatus;
import org.example.project_jpa.exception.item.ItemNotFoundException;
import org.example.project_jpa.exception.member.MemberNotFoundException;
import org.example.project_jpa.exception.order.OrderNotFoundException;
import org.example.project_jpa.repository.cart.CartRepository;
import org.example.project_jpa.repository.item.ItemRepository;
import org.example.project_jpa.repository.member.MemberRepository;
import org.example.project_jpa.repository.order.OrderRepository;
import org.example.project_jpa.repository.order.OrderSearchVo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 주문 서비스
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final MemberRepository memberRepository;
    private final ItemRepository itemRepository;
    private final CartRepository cartRepository;

    /**
     * 주문 생성
     * 트랜잭션 내에서 회원 조회, 상품 조회, 재고 차감, 배송 정보 생성, 주문 생성을 수행
     */
    @Transactional
    public Long createOrder(OrderCreateRequest request) {
        // 1. 회원 조회
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new MemberNotFoundException(request.getMemberId()));

        // 2. 배송 정보 생성
        Delivery delivery = Delivery.builder()
                .address(request.getDeliveryAddress().toEntity())
                .build();

        // 3. 주문 상품 생성 (재고 차감 포함)
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderItemRequest itemRequest : request.getOrderItems()) {
            // 상품 조회
            Item item = itemRepository.findById(itemRequest.getItemId())
                    .orElseThrow(() -> new ItemNotFoundException(itemRequest.getItemId()));

            // 주문 상품 생성 (내부에서 재고 차감)
            OrderItem orderItem = OrderItem.createOrderItem(
                    item,
                    itemRequest.getOrderPrice(),
                    itemRequest.getQuantity()
            );
            orderItems.add(orderItem);
        }

        // 4. 주문 생성
        Order order = Order.createOrder(
                member,
                delivery,
                orderItems.toArray(new OrderItem[0])
        );

        // 5. 주문 저장
        Order savedOrder = orderRepository.save(order);

        return savedOrder.getId();
    }

    /**
     * 장바구니로 주문 생성
     */
    @Transactional
    public Long createOrderFromCart(OrderFromCartRequest request) {
        // 1. 회원 조회
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new MemberNotFoundException(request.getMemberId()));

        // 2. 배송 정보 생성
        Delivery delivery = Delivery.builder()
                .address(request.getDeliveryAddress().toEntity())
                .build();

        // 3. 장바구니 조회
        List<Cart> carts = cartRepository.findAllById(request.getCartIds());
        
        if (carts.isEmpty()) {
            throw new IllegalArgumentException("주문할 장바구니 항목이 없습니다.");
        }

        // 4. 주문 생성 (재고 차감 포함)
        // Order.createOrder(Member, Delivery, Cart...) 메서드 활용
        Order order = Order.createOrder(member, delivery, carts.toArray(new Cart[0]));

        // 5. 주문 저장
        Order savedOrder = orderRepository.save(order);

        // 6. 장바구니 비우기 (주문된 항목만)
        cartRepository.deleteAll(carts);

        return savedOrder.getId();
    }

    /**
     * 주문 목록 조회 (페이징)
     */
    public Page<OrderResponse> getOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(OrderResponse::fromEntity);
    }

    /**
     * 주문 검색 (QueryDSL 동적 쿼리)
     */
    public Page<OrderResponse> searchOrders(OrderSearchVo searchVo, Pageable pageable) {
        // QueryDSL을 통한 동적 검색 (OrderRepositoryImpl 사용)
        return orderRepository.search(searchVo, pageable)
                .map(dto -> OrderResponse.builder()
                        .id(dto.getOrderId())
                        .memberId(dto.getMemberId())
                        .memberName(dto.getMemberName())
                        .status(dto.getStatus())
                        .orderItemCount(0) // DTO Projection에는 없으므로 0 or 추가 쿼리 필요. 성능상 일단 0 또는 별도 처리 권장.
                        .createdAt(dto.getCreatedAt())
                        .build());
    }

    /**
     * 주문 상세 조회
     */
    public OrderDetailResponse getOrderDetail(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return OrderDetailResponse.fromEntity(order);
    }

    /**
     * 주문 취소
     * 주문 상태 확인 후 취소 처리 (재고 복구 포함)
     */
    @Transactional
    public void cancelOrder(Long orderId) {
        // 주문 조회
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // 주문 취소 (내부에서 배송 상태 검증 및 재고 복구)
        order.cancel();
    }

    /**
     * 배송 상태 변경
     */
    @Transactional
    public void updateDeliveryStatus(Long orderId, DeliveryStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        Delivery delivery = order.getDelivery();
        if (delivery == null) {
            throw new IllegalStateException("배송 정보가 없는 주문입니다.");
        }

        delivery.setStatus(status);
        order.updateOderState();
    }
}