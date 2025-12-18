import { http } from './http';
import type { PageResponse, ItemResponse } from '../types/common';

export interface ItemSearchCondition {
    name?: string;     // Internal usage
    minPrice?: number; // Internal usage
    maxPrice?: number; // Internal usage
    categoryId?: number;
}

export interface ItemCreateRequest {
    name: string;
    price: number;
    stockQuantity: number;
}

export interface BookCreateRequest extends ItemCreateRequest {
    author: string;
    isbn: string;
}

export interface AlbumCreateRequest extends ItemCreateRequest {
    artist: string;
    etc?: string; // Optional implied
}

export interface MovieCreateRequest extends ItemCreateRequest {
    director: string;
    actor: string;
}

export interface ItemUpdateRequest {
    name: string;
    price: number;
    stockQuantity: number;
}

export const itemApi = {
    // 상품 목록 조회 (전체)
    getItems: async (page = 0, size = 20) => {
        const response = await http.get<PageResponse<ItemResponse>>('/api/items', {
            params: { page, size, sort: 'id,desc' },
        });
        return response.data;
    },

    // 상품 검색 (검색어, 카테고리, 가격 등)
    searchItems: async (condition: ItemSearchCondition, page = 0, size = 20) => {
        // Backend ItemSearchVo Mapping (Critical)
        const params = {
            nameContains: condition.name || undefined, // empty string check
            priceGoe: condition.minPrice,
            priceLoe: condition.maxPrice,
            categoryId: condition.categoryId,
            page,
            size,
            sort: 'id,desc',
        };

        const response = await http.get<PageResponse<ItemResponse>>('/api/items/search', {
            params,
        });
        return response.data;
    },

    // 상세 조회
    getItem: async (id: number) => {
        const response = await http.get<ItemResponse>(`/api/items/${id}`);
        return response.data;
    },

    // --- Admin Operations ---

    // 도서 등록
    createBook: async (data: BookCreateRequest) => {
        const response = await http.post<{ itemId: number; message: string }>('/api/items/books', data);
        return response.data;
    },

    // 음반 등록
    createAlbum: async (data: AlbumCreateRequest) => {
        const response = await http.post<{ itemId: number; message: string }>('/api/items/albums', data);
        return response.data;
    },

    // 영화 등록
    createMovie: async (data: MovieCreateRequest) => {
        const response = await http.post<{ itemId: number; message: string }>('/api/items/movies', data);
        return response.data;
    },

    // 상품 수정
    updateItem: async (id: number, data: ItemUpdateRequest) => {
        const response = await http.put<{ message: string }>(`/api/items/${id}`, data);
        return response.data;
    },

    // 상품 삭제
    deleteItem: async (id: number) => {
        const response = await http.delete<{ message: string }>(`/api/items/${id}`);
        return response.data;
    },

    // 재고 증가
    addStock: async (id: number, quantity: number) => {
        const response = await http.post<{ message: string }>(`/api/items/${id}/stock/add`, null, {
            params: { quantity }
        });
        return response.data;
    },

    // 재고 감소
    removeStock: async (id: number, quantity: number) => {
        const response = await http.post<{ message: string }>(`/api/items/${id}/stock/remove`, null, {
            params: { quantity }
        });
        return response.data;
    }
};
