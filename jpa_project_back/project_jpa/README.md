# JPA 백엔드 프로젝트

Spring Boot와 JPA를 활용한 전자상거래 백엔드 API 서비스입니다.

## 📌 프로젝트 개요

도메인 주도 설계(DDD) 패턴을 적용한 Spring Boot 애플리케이션으로, 전자상거래 시스템의 핵심 도메인을 구현했습니다. RESTful API와 타입 안전한 쿼리를 제공하며, 포괄적인 API 문서화를 지원합니다.

## 🛠️ 기술 스택

- **언어**: Java 21
- **프레임워크**: Spring Boot 3.3.5
- **데이터**: Spring Data JPA, QueryDSL 5.0.0, MySQL
- **빌드**: Gradle
- **문서화**: Swagger/OpenAPI 3.0
- **테스팅**: JUnit 5, Mockito, AssertJ
- **기타**: Lombok, Docker

## 📂 프로젝트 구조

```
src/
├── main/java/org/example/project_jpa/
│   ├── config/              # 설정 클래스
│   ├── controller/          # REST API 컨트롤러
│   ├── domain/              # 도메인 엔티티
│   │   └── items/           # 상품 하위 타입 (Book, Album, Movie)
│   ├── dto/                 # 데이터 전송 객체
│   │   ├── common/          # 공통 DTO (Address)
│   │   ├── member/          # 회원 관련 DTO
│   │   ├── item/            # 상품 관련 DTO
│   │   ├── order/           # 주문 관련 DTO
│   │   ├── cart/            # 장바구니 관련 DTO
│   │   └── category/        # 카테고리 관련 DTO
│   ├── enums/               # 열거형 클래스
│   ├── exception/           # 비즈니스 예외 처리
│   ├── repository/          # 데이터 접근 계층
│   │   ├── member/          # 회원 도메인 리포지토리
│   │   ├── item/            # 상품 도메인 리포지토리
│   │   ├── order/           # 주문 도메인 리포지토리
│   │   ├── cart/            # 장바구니 리포지토리
│   │   └── category/        # 카테고리 리포지토리
│   └── service/             # 비즈니스 서비스 계층
├── main/resources/
│   └── application-form.yaml  # 설정 템플릿
└── test/                    # 테스트 코드
```

## 🚀 시작하기

### 1. 사전 요구사항

- **JDK 21** 이상
- **MySQL** 데이터베이스
- **Gradle** (./gradlew 사용 가능)

### 2. 데이터베이스 설정

MySQL에서 다음 설정을 완료하세요:

```sql
-- 데이터베이스 생성
CREATE DATABASE jp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 사용자 생성 및 권한 부여 (선택사항)
CREATE USER 'jpuser'@'localhost' IDENTIFIED BY 'jppassword';
GRANT ALL PRIVILEGES ON jp.* TO 'jpuser'@'localhost';
FLUSH PRIVILEGES;
```

### 3. 애플리케이션 설정

`src/main/resources/application-form.yaml` 파일을 참고하여 데이터베이스 설정을 구성하세요.

### 4. 실행

```bash
# 애플리케이션 빌드
./gradlew build

# 애플리케이션 실행
./gradlew bootRun

# Docker를 이용한 실행
docker-compose up --build
```

### 5. 접근

- **애플리케이션**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI 스펙**: http://localhost:8080/v3/api-docs

## 📊 도메인 모델

### 핵심 엔티티

#### Member (회원)
- 회원 정보와 주문 이력 관리
- 임베디드 주소 정보 (`Address`)
- 일대다 관계: `Order`

#### Item (상품)
- **JOINED 상속 전략** 사용
- 하위 타입: `Book`, `Album`, `Movie`
- 재고 관리 비즈니스 로직 포함
- 다대다 관계: `Category` (명시적 `CategoryMap` 엔티티 사용)

#### Order (주문)
- 주문 생성/취소 비즈니스 로직
- 일대일 관계: `Delivery`
- 일대다 관계: `OrderItem`

#### Cart (장바구니)
- 회원별 장바구니 아이템 관리
- 다대일 관계: `Member`, `Item`

### 비즈니스 규칙

1. **재고 관리**
   - `Item.addStock(int quantity)`: 재고 증가
   - `Item.removeStock(int quantity)`: 재고 감소 (`NotEnoughStockException` 발생 가능)

2. **주문 처리**
   - `Order.createOrder()`: 정적 팩토리 메서드로 주문 생성
   - `Order.cancel()`: 배송 상태 검증 후 주문 취소

3. **가격 계산**
   - `OrderItem.getTotalPrice()`: 주문 상품별 총 가격
   - `Order.getTotalPrice()`: 전체 주문 가격

## 🔍 API 문서

### Swagger UI 사용법

1. 애플리케이션 실행 후 http://localhost:8080/swagger-ui.html 접속
2. 각 API 그룹별로 엔드포인트 확인
3. "Try it out" 버튼으로 실시간 API 테스트

### API 그룹

#### 1. Member API (4개 엔드포인트)
- `POST /api/members`: 회원 등록
- `GET /api/members`: 회원 목록 조회 (페이징)
- `GET /api/members/search`: 회원 검색
- `GET /api/members/{id}`: 회원 상세 조회

#### 2. Item API (13개 엔드포인트)
- `POST /api/items/{books|albums|movies}`: 타입별 상품 등록
- `GET /api/items`: 상품 목록 조회 (페이징)
- `GET /api/items/search`: 상품 검색 (QueryDSL 동적 쿼리)
- `GET /api/items/{id}`: 상품 상세 조회
- `PUT /api/items/{id}`: 상품 정보 수정
- `DELETE /api/items/{id}`: 상품 삭제
- `POST /api/items/{id}/stock/add`: 재고 증가
- `POST /api/items/{id}/stock/remove`: 재고 감소

#### 3. Order API (6개 엔드포인트)
- `POST /api/orders`: 직접 주문 생성
- `POST /api/orders/cart`: 장바구니 주문 생성
- `GET /api/orders`: 주문 목록 조회
- `GET /api/orders/search`: 주문 검색
- `GET /api/orders/{id}`: 주문 상세 조회
- `POST /api/orders/{id}/cancel`: 주문 취소
- `PATCH /api/orders/{id}/delivery`: 배송 상태 변경

#### 4. Cart API (4개 엔드포인트)
- `POST /api/carts/{memberId}`: 장바구니 담기
- `GET /api/carts/{memberId}`: 장바구니 조회
- `PUT /api/carts/{memberId}/{cartId}`: 수량 수정
- `DELETE /api/carts/{memberId}/{cartId}`: 장바구니 삭제

#### 5. Category API (6개 엔드포인트)
- `POST /api/categories`: 카테고리 등록
- `GET /api/categories`: 카테고리 목록 (페이징)
- `GET /api/categories/all`: 전체 카테고리 목록
- `GET /api/categories/{id}`: 카테고리 상세 조회
- `GET /api/categories/search`: 카테고리 검색
- `PUT /api/categories/{id}`: 카테고리 수정
- `DELETE /api/categories/{id}`: 카테고리 삭제

## 🧪 테스팅

### 테스트 실행

```bash
# 전체 테스트 실행
./gradlew test

# 특정 테스트 클래스 실행
./gradlew test --tests "org.example.project_jpa.service.MemberServiceTest"
./gradlew test --tests "org.example.project_jpa.service.ItemServiceTest"
./gradlew test --tests "org.example.project_jpa.service.OrderServiceTest"
./gradlew test --tests "org.example.project_jpa.service.CartServiceTest"
```

### 테스트 구조

```
test/
├── java/org/example/project_jpa/
│   ├── ProjectJpaApplicationTests.java  # 컨텍스트 로딩 테스트
│   └── service/                         # 서비스 계층 테스트
│       ├── MemberServiceTest.java       # 회원 서비스 테스트
│       ├── ItemServiceTest.java         # 상품 서비스 테스트
│       ├── OrderServiceTest.java        # 주문 서비스 테스트
│       └── CartServiceTest.java         # 장바구니 서비스 테스트
```

### 테스트 패턴

```java
@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    @DisplayName("회원 등록 성공")
    void createMember_Success() {
        // Given
        MemberCreateRequest request = MemberCreateRequest.builder()
            .name("홍길동")
            .email("hong@example.com")
            .build();

        given(memberRepository.save(any(Member.class)))
            .willReturn(Member.builder().id(1L).build());

        // When
        Long memberId = memberService.createMember(request);

        // Then
        assertThat(memberId).isEqualTo(1L);
    }
}
```

## 🗃️ 데이터베이스

### 테스트 데이터

프로젝트에는 포괄적인 테스트 데이터를 생성하는 SQL 스크립트가 포함되어 있습니다:

```bash
# MySQL에서 테스트 데이터 로드
mysql -h localhost -P 3307 -u root -p jp < insert_test_data.sql
```

**테스트 데이터 포함 내용:**
- 50명의 회원 (한국 이름과 주소)
- 300개의 상품 (도서 100개, 음반 100개, 영화 100개)
- 28개의 카테고리 (가격대, 장르, 특별판)
- 회원당 5-30개의 랜덤 주문

### DDL 모드

- **개발 환경**: `update` (스키마 자동 업데이트)
- **프로덕션 환경**: `validate` (스키마 검증만)

## 🔧 QueryDSL 설정

### Q-클래스 생성

```bash
# QueryDSL Q-클래스 생성
./gradlew compileJava

# 생성 위치 확인
ls build/generated/sources/annotationProcessor/java/main/org/example/project_jpa/domain/
```

### 커스텀 리포지토리 패턴

```java
// 1. 메인 리포지토리 (Spring Data JPA + 커스텀 인터페이스)
public interface MemberRepository extends JpaRepository<Member, Long>, IMemberDSL {
}

// 2. 커스텀 인터페이스
public interface IMemberDSL {
    Page<MemberDto> search(MemberSearchVo vo, Pageable pageable);
}

// 3. 구현 클래스 (반드시 [RepositoryName]Impl 네이밍)
@RequiredArgsConstructor
public class MemberRepositoryImpl implements IMemberDSL {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<MemberDto> search(MemberSearchVo vo, Pageable pageable) {
        // QueryDSL 구현
    }
}
```

## 🚨 예외 처리

### 비즈니스 예외 계층

```
BusinessException (추상 클래스)
├── MemberNotFoundException
├── ItemNotFoundException
├── NotEnoughStockException
├── OrderNotFoundException
├── OrderAlreadyCancelledException
└── CategoryNotFoundException
```

### 전역 예외 처리

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e) {
        // 비즈니스 예외 처리 로직
    }
}
```

## 🔒 보안 고려사항

- 현재 인증/인가 시스템이 구현되지 않음 (추후 Spring Security 추가 예정)
- 입력 검증: Bean Validation 어노테이션 사용
- SQL 인젝션 방지: JPA/QueryDSL 파라미터화된 쿼리
- 민감 정보 노출 방지: 전역 예외 처리기에서 처리

## 📈 성능 최적화

### 쿼리 최적화
- QueryDSL을 통한 동적 쿼리 최적화
- `@QueryProjection`을 이용한 DTO 직접 조회
- 지연 로딩 (Lazy Loading) 기본 사용

### 페이징
- Spring Data의 `Pageable` 인터페이스 활용
- `PageRequest.of(page, size, sort)` 패턴 사용

## 🛠️ 개발 도구

### PowerShell 스크립트

프로젝트에는 API 테스트를 위한 PowerShell 스크립트가 포함되어 있습니다:

- `test_api.ps1`: 기본 API 테스트
- `test_endpoints.ps1`: 종합 엔드포인트 테스트

### Docker 설정

```yaml
# docker-compose.yml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://host.docker.internal:3307/jp
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root1234
```

## 📝 코딩 컨벤션

### 네이밍 규칙
- **클래스**: PascalCase (`MemberService`)
- **메서드/변수**: camelCase (`createMember`)
- **상수**: UPPER_SNAKE_CASE (`DEFAULT_PAGE_SIZE`)
- **패키지**: 소문자, 도메인별 구분 (`org.example.project_jpa.domain`)

### 아키텍처 가이드라인
- 도메인 엔티티에 비즈니스 로직 구현
- 서비스 계층은 도메인 객체 조합
- 컨트롤러는 HTTP 요청/응답 처리에만 집중
- DTO와 엔티티 분리 유지

## 🔄 향후 개발 계획

### Phase 9: 보안 강화
- Spring Security 도입
- JWT 기반 인증/인가
- 역할 기반 접근 제어 (RBAC)

### Phase 10: 성능 최적화
- Redis 캐싱 시스템
- 데이터베이스 인덱싱 최적화
- 비동기 처리 도입

### Phase 11: 모니터링
- Spring Boot Actuator
- 메트릭 수집 및 모니터링
- 로그 분석 시스템

## 🤝 기여 방법

1. 프로젝트 포크
2. 기능 브랜치 생성 (`feature/새로운-기능`)
3. 커밋 후 푸시
4. Pull Request 생성

## 📄 라이센스

이 프로젝트는 교육 목적으로 제작되었습니다.