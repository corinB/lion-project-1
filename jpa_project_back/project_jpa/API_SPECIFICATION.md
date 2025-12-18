# Shopping Mall API Specification

## 🚀 Interactive API Documentation (Swagger UI)

**이 프로젝트는 Swagger/OpenAPI 3.0을 사용하여 대화형 API 문서를 제공합니다.**

### 빠른 접근

애플리케이션 실행 후 브라우저에서 접속:

```
http://localhost:8080/swagger-ui.html
```

### Swagger UI 장점

- ✅ **실시간 API 테스트** - "Try it out" 버튼으로 즉시 API 호출 가능
- ✅ **자동 생성된 문서** - 코드와 항상 동기화된 최신 문서
- ✅ **요청/응답 예제** - 모든 엔드포인트의 예제 자동 생성
- ✅ **Validation 규칙 표시** - Bean Validation 규칙 자동 표시
- ✅ **OpenAPI 스펙 다운로드** - JSON/YAML 형식으로 다운로드 가능

### OpenAPI Specification 다운로드

- **JSON**: `http://localhost:8080/v3/api-docs`
- **YAML**: `http://localhost:8080/v3/api-docs.yaml`

### 활용 방법

1. **Postman으로 Import**: OpenAPI JSON을 Postman에 import
2. **클라이언트 코드 생성**: TypeScript, axios 등 자동 생성
3. **팀 협업**: API 명세 공유 및 문서화

---

## 📋 API 명세서 (상세)

아래는 각 API의 상세 명세입니다. 실제 테스트는 위의 Swagger UI를 사용하는 것을 권장합니다.

---

## 1. Member API (회원)

### 1.1 회원 가입
새로운 회원을 등록합니다.
- **URL**: `POST /api/members`
- **Request Body**:
  ```json
  {
    "name": "홍길동",
    "email": "hong@example.com",
    "password": "password123",
    "phone": "010-1234-5678",
    "role": "USER", // Optional (Default: USER)
    "address": {
      "city": "서울",
      "street": "강남대로 123",
      "zipCode": "06000"
    }
  }
  ```
- **Response**:
  - **201 Created**:
    ```json
    {
      "memberId": 1,
      "message": "회원이 성공적으로 등록되었습니다."
    }
    ```
  - **400 Bad Request**: 입력값 유효성 검증 실패
  - **500 Internal Server Error**: 이메일 중복 등

### 1.2 회원 목록 조회
회원 목록을 페이징하여 조회합니다.
- **URL**: `GET /api/members`
- **Query Parameters**:
  - `page` (int): 페이지 번호 (0부터 시작, 기본값: 0)
  - `size` (int): 페이지 크기 (기본값: 20)
  - `sort` (string): 정렬 기준 (예: `id,desc`)
- **Response**:
  - **200 OK**:
    ```json
    {
      "content": [
        {
          "id": 1,
          "name": "홍길동",
          "email": "hong@example.com",
          "phone": "010-1234-5678",
          "role": "USER",
          "address": { "city": "서울", "street": "강남대로", "zipCode": "06000" },
          "createdAt": "2025-12-08T10:00:00"
        }
      ],
      "pageable": { ... },
      "totalElements": 100,
      "totalPages": 5,
      ...
    }
    ```

### 1.3 회원 검색
조건에 맞는 회원을 검색합니다.
- **URL**: `GET /api/members/search`
- **Query Parameters**:
  - `name` (string): 이름 포함 검색
  - `email` (string): 이메일 검색
  - `city` (string): 도시 검색
  - `page`, `size`, `sort`: 페이징 파라미터
- **Response**: **200 OK** (회원 목록 조회와 동일 구조)

### 1.4 회원 상세 조회
특정 회원의 상세 정보와 주문 통계를 조회합니다.
- **URL**: `GET /api/members/{id}`
- **Response**:
  - **200 OK**:
    ```json
    {
      "id": 1,
      "name": "홍길동",
      "email": "hong@example.com",
      "phone": "010-1234-5678",
      "role": "USER",
      "address": { ... },
      "createdAt": "...",
      "updatedAt": "...",
      "totalOrderCount": 5,
      "completedOrderCount": 3,
      "cancelledOrderCount": 1
    }
    ```

---

## 2. Item API (상품)

### 2.1 상품 등록 (도서/음반/영화)
상품 타입별로 다른 엔드포인트를 사용합니다.
- **URL**:
  - 도서: `POST /api/items/books`
  - 음반: `POST /api/items/albums`
  - 영화: `POST /api/items/movies`
- **Request Body (Book 예시)**:
  ```json
  {
    "name": "JPA 프로그래밍",
    "price": 40000,
    "stockQuantity": 100,
    "author": "김영한",
    "isbn": "978-89-1234"
  }
  ```
- **Response**:
  - **201 Created**: `{ "itemId": 10, "message": "..." }`

### 2.2 상품 목록 조회
상품 목록을 페이징하여 조회합니다.
- **URL**: `GET /api/items`
- **Query Parameters**: `page`, `size`, `sort`
- **Response**: **200 OK** (Page<ItemResponse>)

### 2.3 상품 검색
다양한 조건으로 상품을 검색합니다.
- **URL**: `GET /api/items/search`
- **Query Parameters**:
  - `name` (string): 이름 검색
  - `minPrice` (int): 최소 가격
  - `maxPrice` (int): 최대 가격
  - `page`, `size`: 페이징
- **Response**: **200 OK** (Page<ItemResponse>)

### 2.4 상품 상세 조회
- **URL**: `GET /api/items/{id}`
- **Response**:
  - **200 OK**:
    ```json
    {
      "itemId": 10,
      "name": "JPA 프로그래밍",
      "price": 40000,
      "stockQuantity": 100,
      "itemType": "BOOK",
      "details": {
        "author": "김영한",
        "isbn": "978-89-1234"
      }
    }
    ```

### 2.5 상품 수정
- **URL**: `PUT /api/items/{id}`
- **Request Body**:
  ```json
  {
    "name": "수정된 이름",
    "price": 45000,
    "stockQuantity": 150
  }
  ```
- **Response**: **200 OK**

### 2.6 상품 삭제
- **URL**: `DELETE /api/items/{id}`
- **Response**:
  - **200 OK**: `{ "message": "상품이 삭제되었습니다." }`
  - **409 Conflict**: 주문 내역 등이 존재하여 삭제 불가능한 경우
    ```json
    {
      "status": 409,
      "message": "데이터 무결성 위반 오류가 발생했습니다. (참조하는 데이터가 있어 삭제하거나 수정할 수 없습니다.)",
      "timestamp": "..."
    }
    ```

### 2.7 재고 관리
- **재고 증가**: `POST /api/items/{id}/stock/add?quantity=10`
- **재고 감소**: `POST /api/items/{id}/stock/remove?quantity=5`

---

## 3. Cart API (장바구니)

### 3.1 장바구니 담기
- **URL**: `POST /api/carts/{memberId}`
- **Request Body**:
  ```json
  {
    "itemId": 10,
    "quantity": 2
  }
  ```
- **Response**:
  - **201 Created**:
    ```json
    {
      "cartId": 50,
      "message": "장바구니에 담았습니다."
    }
    ```

### 3.2 내 장바구니 조회
- **URL**: `GET /api/carts/{memberId}`
- **Response**:
  - **200 OK**:
    ```json
    [
      {
        "cartId": 50,
        "itemId": 10,
        "itemName": "JPA 프로그래밍",
        "itemPrice": 40000,
        "itemType": "BOOK",
        "quantity": 2,
        "totalPrice": 80000
      }
    ]
    ```

### 3.3 장바구니 수량 수정
- **URL**: `PUT /api/carts/{memberId}/{cartId}`
- **Request Body**:
  ```json
  {
    "quantity": 5
  }
  ```
- **Response**: **200 OK**

### 3.4 장바구니 삭제
- **URL**: `DELETE /api/carts/{memberId}/{cartId}`
- **Response**: **200 OK**

---

## 4. Order API (주문)

### 4.1 주문 생성 (단건/직접 주문)
- **URL**: `POST /api/orders`
- **Request Body**:
  ```json
  {
    "memberId": 1,
    "deliveryAddress": { "city": "...", "street": "...", "zipCode": "..." },
    "orderItems": [
      { "itemId": 10, "quantity": 1, "orderPrice": 40000 }
    ]
  }
  ```
- **Response**: **201 Created** `{ "orderId": 100, "message": "..." }`

### 4.2 장바구니 주문 생성 (Cart to Order)
장바구니에 담긴 항목들을 선택하여 주문합니다.
- **URL**: `POST /api/orders/cart`
- **Request Body**:
  ```json
  {
    "memberId": 1,
    "cartIds": [50, 51, 52],
    "deliveryAddress": { "city": "...", "street": "...", "zipCode": "..." }
  }
  ```
- **Response**: **201 Created** `{ "orderId": 101, "message": "..." }`

### 4.3 주문 목록 조회
- **URL**: `GET /api/orders`
- **Query Parameters**: `page`, `size`, `sort`
- **Response**: **200 OK** (Page<OrderResponse>)

### 4.4 주문 상세 조회
- **URL**: `GET /api/orders/{id}`
- **Response**:
  - **200 OK**:
    ```json
    {
      "orderId": 100,
      "memberId": 1,
      "memberName": "홍길동",
      "status": "ORDERED",
      "orderDate": "...",
      "deliveryInfo": { "status": "READY", "address": ... },
      "orderItems": [
        { "itemId": 10, "itemName": "...", "orderPrice": 40000, "count": 1 }
      ],
      "totalPrice": 40000
    }
    ```

### 4.5 주문 취소
- **URL**: `POST /api/orders/{id}/cancel`
- **Response**: **200 OK**

### 4.6 배송 상태 변경
- **URL**: `PATCH /api/orders/{id}/delivery`
- **Request Body**:
  ```json
  {
    "status": "IN_PROGRESS" // READY, IN_PROGRESS, COMPLETED, CANCELLED
  }
  ```
- **Response**:
  - **200 OK**:
    ```json
    {
      "message": "배송 상태가 성공적으로 변경되었습니다."
    }
    ```

---

## 5. Category API (카테고리)

### 5.1 카테고리 등록
- **URL**: `POST /api/categories`
- **Request Body**:
  ```json
  {
    "name": "IT/컴퓨터",
    "parentId": null // Optional (상위 카테고리 ID)
  }
  ```
- **Response**:
  - **201 Created**:
    ```json
    {
      "categoryId": 1,
      "message": "카테고리가 성공적으로 등록되었습니다."
    }
    ```

### 5.2 카테고리 목록 조회 (페이징)
- **URL**: `GET /api/categories`
- **Query Parameters**: `page`, `size`, `sort`
- **Response**: **200 OK** (Page<CategoryResponse>)

### 5.3 카테고리 전체 조회 (목록)
모든 카테고리를 리스트로 조회합니다.
- **URL**: `GET /api/categories/all`
- **Response**: **200 OK** (List<CategoryResponse>)

### 5.4 카테고리 상세 조회
특정 카테고리와 연관된 상품 목록 등을 조회할 수 있습니다.
- **URL**: `GET /api/categories/{id}`
- **Response**:
  - **200 OK**:
    ```json
    {
      "id": 1,
      "name": "IT/컴퓨터",
      "items": [ ... ]
    }
    ```

### 5.5 카테고리 검색 (이름)
- **URL**: `GET /api/categories/search`
- **Query Parameters**:
  - `name` (string): 카테고리 이름
- **Response**: **200 OK** (CategoryResponse)

### 5.6 카테고리 수정
- **URL**: `PUT /api/categories/{id}`
- **Request Body**:
  ```json
  {
    "name": "IT/서적"
  }
  ```
- **Response**:
  - **200 OK**: `{ "message": "카테고리가 성공적으로 수정되었습니다." }`

### 5.7 카테고리 삭제
- **URL**: `DELETE /api/categories/{id}`
- **Response**:
  - **200 OK**: `{ "message": "카테고리가 성공적으로 삭제되었습니다." }`
  - **409 Conflict**: 하위 카테고리나 연관된 상품이 존재하여 삭제 불가능한 경우
