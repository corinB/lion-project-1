# Docker 사용 가이드

Spring Boot JPA 프로젝트의 Docker 설정 및 사용 방법을 안내합니다.

## 📋 목차

- [개요](#개요)
- [사전 요구사항](#사전-요구사항)
- [빠른 시작](#빠른-시작)
- [Docker 명령어](#docker-명령어)
- [환경 변수](#환경-변수)
- [문제 해결](#문제-해결)
- [프로덕션 배포](#프로덕션-배포)

---

## 개요

이 Docker 설정은 **Spring Boot 애플리케이션만 컨테이너화**하며, **기존 로컬 MySQL(localhost:3307)에 연결**합니다.

### 주요 특징

- ✅ **멀티 스테이지 빌드**: 이미지 크기 최적화 (~300MB 이하)
- ✅ **기존 MySQL 재사용**: 로컬 MySQL 데이터 그대로 사용
- ✅ **간단한 구조**: Spring Boot 컨테이너 1개만 관리
- ✅ **보안 강화**: non-root 사용자로 실행
- ✅ **크로스 플랫폼**: Windows, Mac, Linux 모두 지원

---

## 사전 요구사항

### 필수 설치

1. **Docker Desktop** (Windows/Mac) 또는 **Docker Engine** (Linux)
   - [Docker 설치 가이드](https://docs.docker.com/get-docker/)
   - Docker Compose 포함 확인

2. **MySQL 서버 실행 중**
   ```bash
   # MySQL이 localhost:3307에서 실행 중인지 확인
   mysql -h localhost -P 3307 -u root -p jp
   ```

3. **데이터베이스 준비**
   - 데이터베이스 이름: `jp`
   - 사용자: `root`
   - 비밀번호: `root1234`
   - 스키마가 생성되어 있거나 Hibernate가 자동 생성 (ddl-auto: update)

---

## 빠른 시작

### 1️⃣ Docker 이미지 빌드 및 실행

```bash
# 프로젝트 디렉토리에서 실행
cd C:\project\jp\jpa_project_back\project_jpa

# 빌드 및 실행 (한 번에)
docker-compose up --build
```

### 2️⃣ 애플리케이션 접속

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs
- **Health Check** (Actuator 활성화 시): http://localhost:8080/actuator/health

### 3️⃣ 중지

```bash
# Ctrl+C (foreground 실행 시)
# 또는
docker-compose down
```

---

## Docker 명령어

### 기본 명령어

```bash
# 빌드 및 실행 (백그라운드)
docker-compose up -d --build

# 로그 확인
docker-compose logs -f app

# 컨테이너 상태 확인
docker-compose ps

# 컨테이너 중지
docker-compose stop

# 컨테이너 중지 및 제거
docker-compose down

# 컨테이너 재시작
docker-compose restart app
```

### 고급 명령어

```bash
# 컨테이너 쉘 접속
docker-compose exec app sh

# 리소스 사용량 확인
docker stats

# 이미지 크기 확인
docker images | grep project-jpa

# 빌드 캐시 없이 재빌드
docker-compose build --no-cache app
```

### 수동 Docker 빌드 (docker-compose 없이)

```bash
# 이미지 빌드
docker build -t project-jpa:latest .

# 컨테이너 실행
docker run -d \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3307/jp \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root1234 \
  --add-host=host.docker.internal:host-gateway \
  --name project-jpa \
  project-jpa:latest

# 로그 확인
docker logs -f project-jpa

# 중지 및 제거
docker stop project-jpa
docker rm project-jpa
```

---

## 환경 변수

### 기본 환경 변수

docker-compose.yml에서 설정된 기본값:

| 변수 | 기본값 | 설명 |
|------|-------|------|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://host.docker.internal:3307/jp` | 데이터베이스 연결 URL |
| `SPRING_DATASOURCE_USERNAME` | `root` | MySQL 사용자명 |
| `SPRING_DATASOURCE_PASSWORD` | `root1234` | MySQL 비밀번호 |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | Hibernate DDL 모드 |
| `SPRING_JPA_SHOW_SQL` | `false` | SQL 로깅 활성화 |
| `SPRING_PROFILES_ACTIVE` | `docker` | Spring 프로파일 |

### 환경 변수 오버라이드

#### 방법 1: docker-compose.yml 직접 수정

```yaml
environment:
  SPRING_DATASOURCE_PASSWORD: new_password
```

#### 방법 2: .env 파일 사용

```bash
# .env 파일 생성
echo "SPRING_DATASOURCE_PASSWORD=new_password" > .env

# 실행
docker-compose up -d
```

#### 방법 3: 명령줄에서 직접 지정

```bash
SPRING_DATASOURCE_PASSWORD=new_password docker-compose up -d
```

---

## 문제 해결

### 1️⃣ Spring Boot가 MySQL에 연결 실패

**증상**:
```
Communications link failure
The last packet sent successfully to the server was 0 milliseconds ago.
```

**해결 방법**:

1. **MySQL 실행 확인**
   ```bash
   # MySQL 서비스 확인
   mysql -h localhost -P 3307 -u root -p jp
   ```

2. **host.docker.internal 연결 확인**
   ```bash
   # 컨테이너에서 호스트 ping 테스트
   docker-compose exec app ping host.docker.internal
   ```

3. **MySQL bind-address 확인** (필요시)
   ```ini
   # my.cnf 또는 my.ini
   [mysqld]
   bind-address = 0.0.0.0
   ```

### 2️⃣ "host.docker.internal: Unknown host" 오류 (Linux)

**원인**: Linux는 기본적으로 `host.docker.internal`을 지원하지 않음

**해결**: docker-compose.yml에 이미 `extra_hosts` 설정이 포함되어 있습니다.

```yaml
extra_hosts:
  - "host.docker.internal:host-gateway"
```

### 3️⃣ 포트 충돌 (8080 already in use)

**해결 방법 1**: docker-compose.yml에서 포트 변경
```yaml
ports:
  - "8081:8080"  # 호스트:8081 → 컨테이너:8080
```

**해결 방법 2**: 기존 프로세스 종료
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID [프로세스ID] /F

# Linux/Mac
lsof -i :8080
kill -9 [프로세스ID]
```

### 4️⃣ 빌드 실패 (Gradle build failed)

**해결 방법**:

1. **로컬에서 먼저 빌드**
   ```bash
   ./gradlew clean build
   ```

2. **빌드 캐시 삭제 후 재시도**
   ```bash
   docker-compose build --no-cache app
   ```

3. **네트워크 문제 확인**
   - Gradle 의존성 다운로드를 위한 인터넷 연결 확인

### 5️⃣ 컨테이너 시작 실패

**로그 확인**:
```bash
docker-compose logs app
```

**일반적인 원인**:
- MySQL이 실행되지 않음
- 환경 변수 오류
- 메모리 부족

---

## 프로덕션 배포

### 환경 변수 설정

프로덕션 환경에서는 `.env.prod` 파일을 생성하여 사용:

```bash
# .env.prod
SPRING_DATASOURCE_URL=jdbc:mysql://production-mysql-host:3306/jp
SPRING_DATASOURCE_USERNAME=prod_user
SPRING_DATASOURCE_PASSWORD=secure_password
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
SPRING_JPA_SHOW_SQL=false
```

### 프로덕션 실행

```bash
# 환경 파일을 지정하여 실행
docker-compose --env-file .env.prod up -d
```

### 보안 권장사항

1. **비밀번호 관리**
   - 환경 변수나 Docker Secrets 사용
   - 코드에 하드코딩 금지

2. **DDL 모드**
   - 프로덕션에서는 `validate` 사용
   - 스키마 변경은 Flyway/Liquibase 사용 권장

3. **SQL 로깅**
   - 프로덕션에서는 `show-sql: false`
   - 민감한 정보 로그 출력 방지

4. **리소스 제한**
   ```yaml
   deploy:
     resources:
       limits:
         cpus: '2'
         memory: 1G
       reservations:
         memory: 512M
   ```

---

## MySQL 데이터 관리

### 테스트 데이터 로드

```bash
# 호스트에서 직접 실행
mysql -h localhost -P 3307 -u root -p jp < insert_test_data.sql
```

### 데이터베이스 백업

```bash
# 백업
mysqldump -h localhost -P 3307 -u root -p jp > backup.sql

# 복원
mysql -h localhost -P 3307 -u root -p jp < backup.sql
```

---

## 추가 정보

### 이미지 크기

- **전체 이미지**: ~280-300MB (Alpine 기반)
- **빌드 스테이지**: 별도 (최종 이미지에 포함 안 됨)

### 성능 최적화

- 멀티 스테이지 빌드로 이미지 크기 최소화
- Gradle 레이어 캐싱으로 빌드 속도 향상
- Alpine Linux 기반으로 보안 강화

### 관련 파일

- `Dockerfile` - 멀티 스테이지 빌드 설정
- `docker-compose.yml` - 컨테이너 오케스트레이션
- `.dockerignore` - 빌드 컨텍스트 최적화
- `src/main/resources/application-docker.yaml` - Docker 프로파일 설정

---

## 도움말

문제가 발생하거나 질문이 있으시면:

1. 로그 확인: `docker-compose logs -f app`
2. 컨테이너 상태: `docker-compose ps`
3. 리소스 사용량: `docker stats`
4. CLAUDE.md 참조

---

**Happy Dockerizing! 🐳**
