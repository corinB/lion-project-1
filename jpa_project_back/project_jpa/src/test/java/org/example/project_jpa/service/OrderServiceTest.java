package org.example.project_jpa.service;

import org.example.project_jpa.domain.*;
import org.example.project_jpa.domain.items.Book;
import org.example.project_jpa.dto.common.AddressDto;
import org.example.project_jpa.dto.order.*;
import org.example.project_jpa.enums.DeliveryStatus;
import org.example.project_jpa.enums.OrderStatus;
import org.example.project_jpa.exception.item.ItemNotFoundException;
import org.example.project_jpa.exception.item.NotEnoughStockException;
import org.example.project_jpa.exception.member.MemberNotFoundException;
import org.example.project_jpa.exception.order.OrderNotFoundException;
import org.example.project_jpa.repository.cart.CartRepository;
import org.example.project_jpa.repository.item.ItemRepository;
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
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService 유닛 테스트")
class OrderServiceTest {

    @InjectMocks
    private OrderService orderService;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private CartRepository cartRepository;

    private Member member;
    private Book book;
    private Order order;
    private AddressDto addressDto;

    @BeforeEach
    void setUp() {
        // Given - 테스트 데이터 준비
        Address memberAddress = Address.builder()
                .city("서울")
                .street("강남대로")
                .zipCode("12345")
                .build();

        member = Member.builder()
                .id(1L)
                .name("홍길동")
                .address(memberAddress)
                .build();

        book = Book.builder()
                .id(1L)
                .name("JPA 프로그래밍")
                .price(30000)
                .stockQuantity(100)
                .author("김영한")
                .isbn("978-1234567890")
                .build();

        Address deliveryAddress = Address.builder()
                .city("부산")
                .street("해운대로")
                .zipCode("54321")
                .build();

        Delivery delivery = Delivery.builder()
                .id(1L)
                .address(deliveryAddress)
                .status(DeliveryStatus.READY)
                .build();

        OrderItem orderItem = OrderItem.builder()
                .id(1L)
                .item(book)
                .price(30000)
                .quantity(2)
                .build();

        order = Order.builder()
                .id(1L)
                .member(member)
                .delivery(delivery)
                .status(OrderStatus.ORDERED)
                .build();
        order.addOrderItem(orderItem);

        addressDto = AddressDto.builder()
                .city("부산")
                .street("해운대로")
                .zipCode("54321")
                .build();
    }

    @Test
    @DisplayName("주문 생성 - 성공")
    void createOrder_Success() {
        // Given
        OrderItemRequest orderItemRequest = OrderItemRequest.builder()
                .itemId(1L)
                .quantity(2)
                .orderPrice(30000)
                .build();

        OrderCreateRequest request = OrderCreateRequest.builder()
                .memberId(1L)
                .orderItems(Arrays.asList(orderItemRequest))
                .deliveryAddress(addressDto)
                .build();

        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(itemRepository.findById(1L)).willReturn(Optional.of(book));
        given(orderRepository.save(any(Order.class))).willReturn(order);

        // When
        Long orderId = orderService.createOrder(request);

        // Then
        assertThat(orderId).isEqualTo(1L);
        verify(memberRepository).findById(1L);
        verify(itemRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    @DisplayName("장바구니 주문 생성 - 성공")
    void createOrderFromCart_Success() {
        // Given
        Long memberId = 1L;
        List<Long> cartIds = Arrays.asList(100L, 101L);
        OrderFromCartRequest request = OrderFromCartRequest.builder()
                .memberId(memberId)
                .cartIds(cartIds)
                .deliveryAddress(addressDto)
                .build();

        Cart cart1 = Cart.builder().id(100L).member(member).item(book).quantity(1).build();
        Cart cart2 = Cart.builder().id(101L).member(member).item(book).quantity(2).build();
        List<Cart> carts = Arrays.asList(cart1, cart2);

        given(memberRepository.findById(memberId)).willReturn(Optional.of(member));
        given(cartRepository.findAllById(cartIds)).willReturn(carts);
        given(orderRepository.save(any(Order.class))).willReturn(order);

        // When
        Long orderId = orderService.createOrderFromCart(request);

        // Then
        assertThat(orderId).isEqualTo(1L);
        verify(cartRepository).deleteAll(carts); // 장바구니 비우기 확인
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    @DisplayName("주문 생성 - 존재하지 않는 회원 예외")
    void createOrder_MemberNotFound() {
        // Given
        OrderItemRequest orderItemRequest = OrderItemRequest.builder()
                .itemId(1L)
                .quantity(2)
                .orderPrice(30000)
                .build();

        OrderCreateRequest request = OrderCreateRequest.builder()
                .memberId(999L)
                .orderItems(Arrays.asList(orderItemRequest))
                .deliveryAddress(addressDto)
                .build();

        given(memberRepository.findById(999L)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(MemberNotFoundException.class)
                .hasMessageContaining("회원을 찾을 수 없습니다");

        verify(memberRepository).findById(999L);
    }

    @Test
    @DisplayName("주문 생성 - 존재하지 않는 상품 예외")
    void createOrder_ItemNotFound() {
        // Given
        OrderItemRequest orderItemRequest = OrderItemRequest.builder()
                .itemId(999L)
                .quantity(2)
                .orderPrice(30000)
                .build();

        OrderCreateRequest request = OrderCreateRequest.builder()
                .memberId(1L)
                .orderItems(Arrays.asList(orderItemRequest))
                .deliveryAddress(addressDto)
                .build();

        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(itemRepository.findById(999L)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessageContaining("상품을 찾을 수 없습니다");

        verify(memberRepository).findById(1L);
        verify(itemRepository).findById(999L);
    }

    @Test
    @DisplayName("주문 생성 - 재고 부족 예외")
    void createOrder_NotEnoughStock() {
        // Given
        OrderItemRequest orderItemRequest = OrderItemRequest.builder()
                .itemId(1L)
                .quantity(200) // 재고(100)보다 많은 수량
                .orderPrice(30000)
                .build();

        OrderCreateRequest request = OrderCreateRequest.builder()
                .memberId(1L)
                .orderItems(Arrays.asList(orderItemRequest))
                .deliveryAddress(addressDto)
                .build();

        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(itemRepository.findById(1L)).willReturn(Optional.of(book));

        // When & Then
        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(NotEnoughStockException.class)
                .hasMessageContaining("재고가 부족합니다");

        verify(memberRepository).findById(1L);
        verify(itemRepository).findById(1L);
    }

    @Test
    @DisplayName("주문 목록 조회 - 페이징 성공")
    void getOrders_Success() {
        // Given
        List<Order> orders = Arrays.asList(order);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(orders, pageable, orders.size());

        given(orderRepository.findAll(pageable)).willReturn(orderPage);

        // When
        Page<OrderResponse> result = orderService.getOrders(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getMemberName()).isEqualTo("홍길동");
        verify(orderRepository).findAll(pageable);
    }

    @Test
    @DisplayName("주문 상세 조회 - 성공")
    void getOrderDetail_Success() {
        // Given
        Long orderId = 1L;
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // When
        OrderDetailResponse result = orderService.getOrderDetail(orderId);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getMemberName()).isEqualTo("홍길동");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.ORDERED);
        assertThat(result.getOrderItems()).hasSize(1);
        assertThat(result.getDelivery()).isNotNull();

        verify(orderRepository).findById(orderId);
    }

    @Test
    @DisplayName("주문 상세 조회 - 존재하지 않는 주문 예외")
    void getOrderDetail_OrderNotFound() {
        // Given
        Long orderId = 999L;
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.getOrderDetail(orderId))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("주문을 찾을 수 없습니다");

        verify(orderRepository).findById(orderId);
    }

    @Test
    @DisplayName("주문 취소 - 성공")
    void cancelOrder_Success() {
        // Given
        Long orderId = 1L;
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        int originalStock = book.getStockQuantity();
        int orderQuantity = order.getOrderItems().get(0).getQuantity();

        // When
        orderService.cancelOrder(orderId);

        // Then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(book.getStockQuantity()).isEqualTo(originalStock + orderQuantity); // 재고 복구 확인

        verify(orderRepository).findById(orderId);
    }

    @Test
    @DisplayName("주문 취소 - 이미 배송 완료된 주문 예외")
    void cancelOrder_AlreadyDelivered() {
        // Given
        Long orderId = 1L;
        order.getDelivery().setStatus(DeliveryStatus.COMPLETED); // 배송 완료 상태로 변경
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // When & Then
        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("이미 배송이 완료된 상품은 취소가 불가능합니다");

        verify(orderRepository).findById(orderId);
    }

    @Test
    @DisplayName("배송 상태 변경 - 성공 (배송 완료로 변경 시 주문 상태도 완료)")
    void updateDeliveryStatus_Success() {
        // Given
        Long orderId = 1L;
        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // When
        orderService.updateDeliveryStatus(orderId, DeliveryStatus.COMPLETED);

        // Then
        assertThat(order.getDelivery().getStatus()).isEqualTo(DeliveryStatus.COMPLETED);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);

        verify(orderRepository).findById(orderId);
    }

    @Test
    @DisplayName("배송 상태 변경 - 존재하지 않는 주문 예외")
    void updateDeliveryStatus_OrderNotFound() {
        // Given
        Long orderId = 999L;
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.updateDeliveryStatus(orderId, DeliveryStatus.IN_PROGRESS))
                .isInstanceOf(OrderNotFoundException.class);

        verify(orderRepository).findById(orderId);
    }
}