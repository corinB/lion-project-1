# 🚀 EC2 배포 가이드 (Frontend)

이 가이드는 **Amazon Linux 2** 또는 **Ubuntu** 인스턴스에서 React 프론트엔드를 배포하는 방법을 설명합니다.

---

## 1단계: 준비 작업 (내 컴퓨터)

방금 수정한 코드가 적용된 이미지를 새로 만들어서 올려야 합니다. (CORS 수정본)

```bash
# 1. 태그 생성 (latest 태그 사용 권장)
docker build -t qor7777777/p1-front:latest .

# 2. Docker Hub에 로그인 (이미 되어있다면 생략)
docker login

# 3. 이미지 푸시
docker push qor7777777/p1-front:latest
```

---

## 2단계: EC2 서버 접속 및 설정

EC2 터미널에 접속(`ssh`)한 후 아래 명령어들을 순서대로 입력하세요.

### 1. Docker 설치 (Amazon Linux 2 기준)
```bash
# 시스템 업데이트
sudo yum update -y

# 도커 설치
sudo amazon-linux-extras install docker -y
sudo service docker start
sudo usermod -a -G docker ec2-user

# 도커 컴포즈 설치
sudo curl -L "https://github.com/docker/compose/releases/download/v2.21.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# (중요) 권한 적용을 위해 로그아웃 후 다시 접속!
exit
```

---

## 3단계: 배포 실행

다시 EC2에 접속한 후 프로젝트 폴더를 만들고 파일을 세팅합니다.

### 1. 폴더 생성 및 이동
```bash
mkdir my-project
cd my-project
```

### 2. 설정 파일 업로드 (또는 생성)
로컬에 있는 `docker-compose.yml`과 `nginx.conf` 내용을 EC2에 복사해 넣습니다.

**`vi docker-compose.yml` 입력 후 붙여넣기:**
```yaml
version: '3.8'
services:
  jpa-front:
    image: qor7777777/p1-front:latest
    container_name: jpa-front-container
    ports:
      - "80:80"
    restart: always
    extra_hosts:
      - "host.docker.internal:host-gateway"
    volumes:
      - ./nginx.conf:/etc/nginx/conf.d/default.conf
```

**`vi nginx.conf` 입력 후 붙여넣기:**
```nginx
server {
    listen 80;
    location / {
        root   /usr/share/nginx/html;
        index  index.html index.htm;
        try_files $uri $uri/ /index.html;
    }
    location /api {
        proxy_pass http://host.docker.internal:8080; # 백엔드 주소
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

### 3. 실행
```bash
docker-compose up -d
```

---

## 4단계: 문제 해결 (Troubleshooting)

**Q. 502 Bad Gateway 에러가 떠요!**
- 백엔드(Spring Boot)가 죽었거나 8080 포트가 안 열려있는 경우입니다.
- 백엔드가 켜져 있는지 확인: `docker ps`
- `nginx.conf`의 `proxy_pass` 주소가 맞는지 확인하세요.

**Q. 사이트 접속이 안 돼요!**
- EC2 보안 그룹(Security Group)에서 **인바운드 규칙**에 `TCP 80` 포트가 열려있는지 확인하세요.
