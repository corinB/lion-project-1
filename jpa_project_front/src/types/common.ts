// 공통 페이징 응답
export interface PageResponse<T> {
    content: T[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number;
    first: boolean;
    last: boolean;
    empty: boolean;
    // pageable details omitted for brevity unless needed
}

// 주소 타입
export interface Address {
    city: string;
    street: string;
    zipCode: string;
}

// 회원 응답 타입 (MemberResponse)
export interface MemberResponse {
    id: number;
    name: string;
    email: string;
    phone: string;
    role: 'USER' | 'ADMIN';
    address: Address;
    createdAt: string;
}

// 상품 응답 타입 (ItemResponse - ItemDetailResponse는 상속)
export interface ItemResponse {
    id: number; // 중요: itemId가 아니라 id
    name: string;
    price: number;
    stockQuantity: number;
    itemType: 'BOOK' | 'ALBUM' | 'MOVIE';
    createdAt: string;
}

// 카테고리 응답
export interface CategoryResponse {
    id: number; // categoryId가 아니라 id (확인 필요: 백엔드 DTO는 id 또는 categoryId?)
    // -> 백엔드 Swagger: CategoryResponse { id, name, ... } -> id가 맞음.
    name: string;
    itemCount: number;
}
