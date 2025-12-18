import { http } from './http';

export interface CartResponse {
    cartId: number;
    itemId: number;
    itemName: string;
    itemPrice: number;
    quantity: number;
    totalPrice: number;
    itemType: string;
}

export const cartApi = {
    // 목록 조회
    getCartItems: async (memberId: number) => {
        const response = await http.get<CartResponse[]>(`/api/carts/${memberId}`);
        return response.data;
    },

    // 담기
    addToCart: async (memberId: number, itemId: number, quantity: number) => {
        const response = await http.post(`/api/carts/${memberId}`, { itemId, quantity });
        return response.data;
    },

    // 수량 변경
    updateCartItem: async (memberId: number, cartId: number, quantity: number) => {
        const response = await http.put(`/api/carts/${memberId}/${cartId}`, { quantity });
        return response.data;
    },

    // 삭제
    deleteCartItem: async (memberId: number, cartId: number) => {
        const response = await http.delete(`/api/carts/${memberId}/${cartId}`);
        return response.data;
    }
};
