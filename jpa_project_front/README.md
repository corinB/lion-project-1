# JPA 프론트엔드 프로젝트

React TypeScript와 현대적 상태 관리를 활용한 전자상거래 프론트엔드 애플리케이션입니다.

## 📌 프로젝트 개요

이 프로젝트는 JPA 백엔드 API와 연동되는 React 기반 전자상거래 프론트엔드입니다. 사용자는 상품을 탐색하고, 장바구니에 담고, 주문할 수 있으며, 관리자는 상품을 관리할 수 있는 인터페이스를 제공합니다.

## 🛠️ 기술 스택

- **React 19**: 최신 React 기능 활용
- **TypeScript**: 타입 안전성 보장
- **Vite**: 빠른 개발 서버 및 빌드 도구
- **Tailwind CSS v4**: 모던 유틸리티 스타일링
- **React Query (TanStack Query)**: 서버 상태 관리
- **Zustand**: 클라이언트 상태 관리
- **React Router v7**: 라우팅
- **Axios**: HTTP 클라이언트

## 📂 프로젝트 구조

```
src/
├── api/                     # API 클라이언트 및 HTTP 설정
│   ├── http.ts              # Axios 인스턴스 및 인터셉터
│   ├── itemApi.ts           # 상품 API 함수
│   ├── memberApi.ts         # 회원 API 함수
│   ├── cartApi.ts           # 장바구니 API 함수
│   └── ...                  # 기타 도메인 API
├── components/              # 재사용 가능한 React 컴포넌트
│   ├── common/              # 공통 컴포넌트 (버튼, 입력 등)
│   ├── layout/              # 레이아웃 컴포넌트
│   └── ...                  # 도메인별 컴포넌트
├── pages/                   # 라우트 레벨 페이지 컴포넌트
│   ├── admin/               # 관리자 페이지
│   ├── auth/                # 인증 관련 페이지
│   ├── shop/                # 쇼핑 관련 페이지
│   └── ...                  # 기타 페이지
├── store/                   # Zustand 상태 관리
│   ├── authStore.ts         # 인증 상태
│   └── ...                  # 기타 글로벌 상태
├── types/                   # TypeScript 타입 정의
│   ├── common.ts            # 공통 타입 정의
│   └── ...                  # 도메인별 타입
├── hooks/                   # 커스텀 React 훅 (계획됨)
│   ├── useItems.ts          # 상품 관련 훅
│   ├── useCategories.ts     # 카테고리 관련 훅
│   └── ...                  # 기타 도메인 훅
└── assets/                  # 정적 리소스 (이미지, 아이콘 등)
```

## 🚀 시작하기

### 1. 사전 요구사항

- **Node.js**: v18 이상
- **npm**: v8 이상
- **백엔드 서버**: `http://localhost:8080`에서 실행 중이어야 함

### 2. 의존성 설치

```bash
npm install
```

### 3. 개발 서버 실행

```bash
npm run dev
```

애플리케이션이 http://localhost:5173 에서 실행됩니다.

### 4. 기타 명령어

```bash
# 프로덕션 빌드
npm run build

# 코드 린팅
npm run lint

# 프로덕션 빌드 미리보기
npm run preview
```

## 🏗️ 아키텍처 개요

### 상태 관리 전략

#### 서버 상태 (React Query)
- 백엔드 API로부터 가져오는 모든 데이터
- 캐싱, 동기화, 백그라운드 업데이트 자동 처리
- 낙관적 업데이트 및 에러 처리

#### 클라이언트 상태 (Zustand)
- 사용자 인증 정보
- 글로벌 UI 상태 (테마, 언어 등)
- localStorage 연동으로 지속성 보장

#### 컴포넌트 상태 (React Hooks)
- 로컬 UI 상태 (폼 입력, 모달 표시 등)
- 컴포넌트별 일시적 상태

### API 레이어

#### HTTP 클라이언트 (`src/api/http.ts`)
```typescript
// 기본 Axios 인스턴스
const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
});

// 요청 인터셉터
api.interceptors.request.use((config) => {
  // 인증 토큰 추가 (향후 구현)
  return config;
});

// 응답 인터셉터
api.interceptors.response.use(
  (response) => response,
  (error) => {
    // 에러 처리 로직
    return Promise.reject(error);
  }
);
```

#### API 함수 구조
각 도메인별로 API 함수를 분리하여 관리:

```typescript
// src/api/itemApi.ts
export const itemApi = {
  getItems: (page = 0, size = 20) =>
    api.get<PageResponse<ItemResponse>>('/api/items', { params: { page, size } }),

  getItem: (id: number) =>
    api.get<ItemDetailResponse>(`/api/items/${id}`),

  searchItems: (params: ItemSearchParams) =>
    api.get<PageResponse<ItemResponse>>('/api/items/search', { params }),

  createBook: (data: BookCreateRequest) =>
    api.post('/api/items/books', data),

  // ... 기타 API 함수
};
```

## 📋 핵심 기능

### 1. 상품 카탈로그
- **상품 목록**: 페이지네이션과 검색 필터링
- **상품 상세**: 상품 정보, 재고 상태, 리뷰
- **카테고리 탐색**: 카테고리별 상품 필터링

### 2. 장바구니
- **상품 추가**: 상품 상세 페이지에서 장바구니에 추가
- **수량 조절**: 장바구니에서 상품 수량 변경
- **총 가격 계산**: 실시간 가격 업데이트

### 3. 주문 관리
- **주문 생성**: 장바구니 또는 직접 주문
- **주문 내역**: 사용자별 주문 히스토리
- **주문 상태 추적**: 주문에서 배송까지 상태 확인

### 4. 사용자 관리
- **회원가입/로그인**: 사용자 인증 (계획됨)
- **프로필 관리**: 개인정보 및 주소 관리
- **주문 히스토리**: 과거 주문 내역 조회

### 5. 관리자 기능
- **상품 관리**: 상품 CRUD 작업
- **재고 관리**: 재고 추가/감소
- **주문 관리**: 주문 상태 변경 및 배송 관리

## 🔄 개발 중인 아키텍처 개선

### Hook 기반 아키텍처 (Phase 6)

현재 "Fat Components"에서 "Custom Hook Layer"로 리팩토링을 진행 중입니다:

#### 계획된 Hook 구조
```typescript
// src/hooks/useItems.ts
export const useItems = (condition?: ItemSearchCondition, page = 0, size = 20) => {
  return useQuery({
    queryKey: ['items', condition, page, size],
    queryFn: () => itemApi.searchItems({ ...condition, page, size }),
    keepPreviousData: true, // 페이지네이션 UX 개선
  });
};

export const useItem = (itemId: number) => {
  return useQuery({
    queryKey: ['item', itemId],
    queryFn: () => itemApi.getItem(itemId),
    enabled: !!itemId,
  });
};
```

#### Mutation Hooks
```typescript
// src/hooks/useItemMutations.ts
export const useCreateItem = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ type, data }: CreateItemParams) => {
      switch (type) {
        case 'BOOK': return itemApi.createBook(data);
        case 'ALBUM': return itemApi.createAlbum(data);
        case 'MOVIE': return itemApi.createMovie(data);
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries(['items']);
    },
  });
};
```

## 🧪 테스팅 전략

### 현재 상태
현재 공식적인 테스팅 프레임워크가 설정되어 있지 않지만, 프로젝트 구조는 다음과 같은 테스팅 도구 추가를 지원합니다:

### 추가 예정 테스팅 도구

#### 단위 테스트 (Vitest + Testing Library)
```bash
# 추가 예정 의존성
npm install -D vitest @testing-library/react @testing-library/jest-dom
```

#### E2E 테스트 (Playwright)
```bash
# 추가 예정 의존성
npm install -D @playwright/test
```

## 📱 반응형 디자인

### 브레이크포인트 전략
```css
/* Tailwind CSS 기본 브레이크포인트 활용 */
sm: 640px   /* 태블릿 */
md: 768px   /* 태블릿 큰 화면 */
lg: 1024px  /* 데스크톱 */
xl: 1280px  /* 데스크톱 큰 화면 */
```

### 모바일 우선 설계
- 작은 화면부터 시작하여 점진적 향상
- 터치 친화적 인터페이스 요소
- 빠른 로딩을 위한 이미지 최적화

## 🚀 성능 최적화

### 현재 적용된 최적화
- **Vite**: 빠른 HMR (Hot Module Replacement)
- **React Query**: 데이터 캐싱 및 중복 요청 방지
- **Zustand**: 경량 상태 관리

### 추후 적용 예정
- **코드 스플리팅**: React.lazy와 Suspense
- **이미지 지연 로딩**: Intersection Observer
- **서비스 워커**: 오프라인 지원 및 캐싱

## 📊 개발 현황

### 완료된 기능 ✅
- 기본 프로젝트 구조 설정
- Vite + React + TypeScript 설정
- Tailwind CSS 스타일링 시스템
- API 클라이언트 구조 (Axios + 인터셉터)
- 기본 라우팅 구조
- Zustand 상태 관리 설정

### 진행 중인 작업 🚧
- Hook 기반 아키텍처로 리팩토링
- 핵심 훅 구현 (`useItems`, `useCategories`)
- 컴포넌트에서 Hook으로 로직 분리

### 향후 계획 📋
- 사용자 인증 시스템
- 완전한 주문 플로우 구현
- 관리자 대시보드
- 테스팅 프레임워크 도입
- PWA 기능 추가

## 🛠️ 개발 도구

### VS Code 확장 프로그램 권장사항
- **ES7+ React/Redux/React-Native snippets**
- **Tailwind CSS IntelliSense**
- **TypeScript Importer**
- **Auto Rename Tag**
- **Prettier - Code formatter**

## 🔄 Git 워크플로우

### 브랜치 전략
- `main`: 프로덕션 브랜치
- `develop`: 개발 브랜치
- `feature/기능명`: 기능 개발 브랜치
- `bugfix/이슈번호`: 버그 수정 브랜치

### 커밋 메시지 규칙
```
타입(범위): 제목

본문 (선택사항)

푸터 (선택사항)
```

**타입:**
- `feat`: 새로운 기능
- `fix`: 버그 수정
- `refactor`: 코드 리팩토링
- `style`: 스타일 변경
- `docs`: 문서 업데이트

## 🤝 기여 방법

1. 프로젝트 포크
2. 기능 브랜치 생성 (`git checkout -b feature/새로운-기능`)
3. 변경사항 커밋 (`git commit -m 'feat: 새로운 기능 추가'`)
4. 브랜치에 푸시 (`git push origin feature/새로운-기능`)
5. Pull Request 생성

## 📄 라이센스

이 프로젝트는 교육 목적으로 제작되었습니다.
