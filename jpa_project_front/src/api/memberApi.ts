import { http } from './http';
import type { MemberResponse, PageResponse, Address } from '../types/common';

export interface MemberCreateRequest {
    name: string;
    email: string; // Login ID
    password?: string; // 백엔드 로직상 저장되지만 검증은 안 될 수도 있음
    phone: string;
    role: 'USER' | 'ADMIN'; // 기본적으로 USER
    address: Address;
}

export const memberApi = {
    // 회원 등록
    signup: async (data: MemberCreateRequest) => {
        const response = await http.post<{ id: number }>('/api/members', data);
        return response.data;
    },

    // 회원 목록 조회 (검색 - 로그인 시뮬레이션용)
    searchMembers: async (email: string) => {
        // 백엔드 MemberSearchVo 바인딩 필요 (name, email 등)
        const response = await http.get<PageResponse<MemberResponse>>('/api/members/search', {
            params: { email }, // 정확히 일치하는 이메일 검색 기대
        });
        return response.data;
    },

    // 내 정보 조회
    getMember: async (id: number) => {
        const response = await http.get<MemberResponse>(`/api/members/${id}`);
        return response.data;
    },
};
