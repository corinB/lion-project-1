# JPA 풀스택 프로젝트 (JP)

Spring Boot와 React를 활용한 현대적인 전자상거래 애플리케이션입니다.

## 📌 프로젝트 개요

이 프로젝트는 **Spring Boot** 백엔드와 **React TypeScript** 프론트엔드로 구성된 풀스택 전자상거래 애플리케이션입니다. 도메인 주도 설계(DDD), RESTful API, 타입 안전성을 갖춘 현대적인 웹 개발 사례를 보여줍니다.

### 🛠️ 기술 스택

**백엔드:**
- Java 21, Spring Boot 3.3.5, Spring Data JPA
- QueryDSL 5.0.0 (타입 안전 쿼리)
- MySQL, Gradle, Docker
- Swagger/OpenAPI 3.0

**프론트엔드:**
- React 19, TypeScript, Vite
- Tailwind CSS v4
- Zustand + React Query (상태 관리)
- React Router v7

## 📂 프로젝트 구조

```
jp/
├── jpa_project_back/      # Spring Boot 백엔드 서비스
│   └── project_jpa/       # 메인 백엔드 애플리케이션
├── jpa_project_front/     # React TypeScript 프론트엔드
├── CLAUDE.md             # Claude Code 개발 가이드
├── GEMINI.md             # 프로젝트 문서 개요
└── README.md             # 이 파일
```

## 🚀 빠른 시작

### 사전 요구사항

- **Java:** JDK 21+
- **Node.js:** v18+
- **Docker:** Docker Desktop 또는 Engine
- **MySQL:** 로컬에서 포트 3307로 실행 (스키마: `jp`, 계정: `root`/`root1234`)

### 1. 데이터베이스 설정

MySQL을 포트 3307에서 실행하고 `jp` 데이터베이스를 생성하세요:

```sql
CREATE DATABASE jp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'root'@'localhost' IDENTIFIED BY 'root1234';
GRANT ALL PRIVILEGES ON jp.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
```

### 2. 백엔드 실행

```bash
cd jpa_project_back/project_jpa
./gradlew bootRun
```

**접근 주소:**
- 애플리케이션: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

### 3. 프론트엔드 실행

```bash
cd jpa_project_front
npm install
npm run dev
```

**접근 주소:**
- 애플리케이션: http://localhost:5173

## 📊 개발 현황

### 백엔드 (Phase 8 완료 ✅)

**완료된 기능:**
- 회원 관리 (등록, 검색, 상세 조회)
- 상품 관리 (다형성 지원: 도서/음반/영화)
- 주문 관리 (생성, 취소, 배송 상태)
- 장바구니 기능
- 카테고리 관리
- 재고 관리 시스템

**기술적 특징:**
- 도메인 주도 설계 (DDD) 패턴
- QueryDSL을 활용한 동적 쿼리
- 전역 예외 처리
- 페이지네이션 지원
- Swagger를 통한 API 문서화

### 프론트엔드 (Phase 6 진행중 🚧)

**현재 상태:**
- 기본 아키텍처 구축 완료
- API 통신 레이어 구현
- 컴포넌트 기반 구조

**진행중인 작업:**
- "Fat Components"에서 "Custom Hook Layer" 아키텍처로 리팩토링
- 핵심 훅 구현 (`useItems`, `useCategories`)

## 🏗️ 아키텍처 개요

### 백엔드 아키텍처 (도메인 주도 설계)

**핵심 도메인:**
- **Member**: 회원 관리 (주소 임베딩, 주문 관계)
- **Item**: 상품 카탈로그 (JOINED 상속: Book/Album/Movie)
- **Order**: 주문 관리 (비즈니스 로직 포함)
- **OrderItem**: 주문-상품 연결 (수량/가격 비즈니스 규칙)
- **Delivery**: 배송 상태 관리
- **Category**: 상품 분류 (명시적 다대다 관계)
- **Cart**: 장바구니 기능

**주요 패턴:**
- Repository 패턴 (QueryDSL 커스텀 구현)
- 정적 팩토리 메서드 (`Order.createOrder()`)
- 비즈니스 예외 처리
- DTO 프로젝션 (`@QueryProjection`)

### 프론트엔드 아키텍처 (현대적 React)

**상태 관리 전략:**
- **서버 상태**: React Query (캐싱, 동기화)
- **클라이언트 상태**: Zustand (인증 상태)
- **컴포넌트 상태**: React 훅

**프로젝트 구조:**
```
src/
├── api/           # HTTP 클라이언트 및 API 함수
├── components/    # 재사용 가능한 React 컴포넌트
├── pages/         # 라우트 레벨 페이지 컴포넌트
├── store/         # Zustand 상태 관리
├── types/         # TypeScript 타입 정의
└── assets/        # 정적 리소스
```

## 📖 API 문서

백엔드는 Swagger를 통해 포괄적인 API 문서를 제공합니다:

**Swagger UI 접근:** http://localhost:8080/swagger-ui.html

**API 그룹:**
- **Member API** (4개 엔드포인트): 회원 등록, 검색, 프로필 관리
- **Item API** (13개 엔드포인트): 상품 카탈로그 (다형성 타입 지원)
- **Order API** (6개 엔드포인트): 주문 생명주기 관리
- **Cart API** (4개 엔드포인트): 장바구니 작업
- **Category API** (6개 엔드포인트): 상품 분류

## 🧪 테스팅

### 백엔드 테스팅
**프레임워크:** JUnit 5 + Mockito + AssertJ

**테스트 클래스:**
- `MemberServiceTest`: 회원 등록 및 검색
- `ItemServiceTest`: 상품 관리 및 재고 제어
- `OrderServiceTest`: 주문 생성 및 취소
- `CartServiceTest`: 장바구니 작업

### 프론트엔드 테스팅
현재 공식 테스팅 프레임워크가 설정되어 있지 않습니다. 프로젝트 구조는 Jest/Vitest(유닛 테스트)와 Playwright(E2E 테스트) 추가를 지원합니다.

## 🚀 개발 가이드라인

### 백엔드 개발
```bash
# 빌드
./gradlew build

# 테스트 실행
./gradlew test

# 특정 테스트 클래스 실행
./gradlew test --tests "org.example.project_jpa.service.MemberServiceTest"

# Docker로 실행
docker-compose up --build
```

### 프론트엔드 개발
```bash
# 개발 서버 시작
npm run dev

# 프로덕션 빌드
npm run build

# 코드 린팅
npm run lint
```

## 📋 주요 도메인 규칙

### 재고 관리
- 재고 작업은 원자적이며 `NotEnoughStockException` 발생
- 도메인 메서드 사용: `Item.addStock()`, `Item.removeStock()`

### 주문 관리
- 주문은 정적 팩토리 메서드 사용: `Order.createOrder()`
- 주문 취소는 배송 상태 검증 후 진행
- OrderItem은 가격 계산 및 취소 시 재고 복원 처리

### 카테고리 매핑
- 다대다 관계는 명시적 `CategoryMap` 엔티티 사용
- 고유 제약조건 제공 및 메타데이터 확장 가능

## 🔧 개발 환경 설정

### IDE 설정 권장사항
- **IntelliJ IDEA**: Spring Boot, Lombok, QueryDSL 플러그인
- **VS Code**: Java Extension Pack, Spring Boot Extension Pack

### 데이터베이스 관리
- MySQL Workbench 또는 DBeaver 권장
- 테스트 데이터: `insert_test_data.sql` 스크립트 활용

## 🤝 기여 가이드라인

1. **이슈 생성**: 버그 리포트나 기능 요청 시 이슈 생성
2. **브랜치 전략**: `feature/기능명` 또는 `bugfix/이슈번호` 형태
3. **커밋 메시지**: 명확하고 구체적인 한국어 커밋 메시지 작성
4. **코드 리뷰**: PR 생성 후 코드 리뷰 요청

## 📄 라이센스

이 프로젝트는 교육 목적으로 제작되었습니다.

## 📞 지원

- 프로젝트 관련 질문: 이슈 탭에서 질문 생성
- 버그 리포트: 이슈 템플릿 사용하여 상세 정보 제공