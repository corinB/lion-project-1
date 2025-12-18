import axios from 'axios';

// 백엔드 API 주소 (환경 변수 사용, 없을 시 로컬 기본값)
const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const http = axios.create({
    baseURL: BASE_URL,
    headers: {
        'Content-Type': 'application/json',
    },
    withCredentials: true, // CORS 쿠키/세션 처리 시 필요할 수 있음
});

// 요청 인터셉터
http.interceptors.request.use(
    (config) => {
        // TODO: 토큰이 있다면 헤더에 추가
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// 응답 인터셉터
http.interceptors.response.use(
    (response) => {
        return response;
    },
    (error) => {
        // 에러 공통 처리
        if (error.response) {
            console.error('API Error:', error.response.data);
        } else {
            console.error('Network Error:', error.message);
        }
        return Promise.reject(error);
    }
);
