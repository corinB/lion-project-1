import { http } from './http';
import type { PageResponse, Address } from '../types/common';

// 주문 상태 Enum
export type OrderStatus = 'ORDER' | 'CANCEL';
export type DeliveryStatus = 'READY' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export interface OrderItemDto {
    itemId: number;
    itemName: string;
    orderPrice: number;
    count: number;
    totalPrice: number;
}

export interface OrderResponse {
    id: number;
    memberId: number;
    memberName: string;
    status: OrderStatus;
    createdAt: string;
    orderItemCount: number;
}

// 직접 주문 요청 DTO
export interface OrderCreateRequest {
    memberId: number;
    deliveryAddress: Address;
    orderItems: {
        itemId: number;
        quantity: number;
        orderPrice: number;
    }[];
}

// 장바구니 주문 요청 DTO
export interface CartOrderRequest {
    memberId: number;
    cartIds: number[];
    deliveryAddress: Address;
}

// 주문 상세 응답 DTO
export interface OrderDetailResponse {
    id: number;
    memberId: number;
    memberName: string;
    status: OrderStatus;
    createdAt: string;
    updatedAt: string;
    orderItems: {
        orderItemId: number;
        itemId: number;
        itemName: string;
        orderPrice: number;
        quantity: number;
        totalPrice: number;
    }[];
    delivery: {
        deliveryId: number;
        address: Address;
        status: DeliveryStatus;
    };
    totalPrice: number;
}

export const orderApi = {
    // ... existing list ...

    // 주문 상세 조회
    getOrderDetail: async (orderId: number) => {
        const response = await http.get<OrderDetailResponse>(`/api/orders/${orderId}`);
        return response.data;
    },

    // 직접 주문
    createOrder: async (data: OrderCreateRequest) => {
        const response = await http.post<{ orderId: number }>('/api/orders', data);
        return response.data;
    },

    // 장바구니 주문
    createOrderFromCart: async (data: CartOrderRequest) => {
        const response = await http.post<{ orderId: number }>('/api/orders/cart', data);
        return response.data;
    },

    // 내 주문 목록 조회 (사용자용)
    getMyOrders: async (memberId: number, page = 0, size = 10) => {
        // 백엔드 Search API 사용 (MemberId로 필터링)
        const response = await http.get<PageResponse<OrderResponse>>('/api/orders/search', {
            params: {
                memberId,
                page,
                size,
                sort: 'id,desc'
            },
        });
        return response.data;
    },

    // 전체 주문 목록 조회 (관리자용)
    getAllOrders: async (page = 0, size = 10) => {
        const response = await http.get<PageResponse<OrderResponse>>('/api/orders', {
            params: {
                page,
                size,
                sort: 'id,desc'
            },
        });
        return response.data;
    },

    // 주문 취소
    cancelOrder: async (orderId: number) => {
        const response = await http.post(`/api/orders/${orderId}/cancel`);
        return response.data;
    },

    // 배송 상태 변경 (관리자용)
    updateDeliveryStatus: async (orderId: number, status: DeliveryStatus) => {
        const response = await http.patch<{ message: string }>(`/api/orders/${orderId}/delivery`, { status });
        return response.data;
    }
};
