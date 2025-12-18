# 📋 EC2 배포 순서 (Checklist)

이미지 푸시가 완료되었으므로, 이제 EC2 서버에서의 작업만 남았습니다.
아래 순서대로 하나씩 체크하며 진행하세요.

## 1단계: EC2 접속 및 도커 설치
- [ ] **EC2 SSH 접속**: 터미널에서 `ssh -i key.pem ec2-user@<IP주소>` 로 접속.
- [ ] **도커 설치 여부 확인**: `docker -v` 입력.
    - 버전이 뜨면 **패스**.
    - `command not found` 뜨면 아래 명령어로 설치:
      ```bash
      sudo yum update -y
      sudo amazon-linux-extras install docker -y
      sudo service docker start
      sudo usermod -a -G docker ec2-user
      # (중요) 설치 후 'exit' 입력하여 로그아웃 했다가 다시 접속해야 권한 적용됨!
      ```
- [ ] **도커 컴포즈 설치**:
      ```bash
      sudo curl -L "https://github.com/docker/compose/releases/download/v2.21.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
      sudo chmod +x /usr/local/bin/docker-compose
      ```

## 2단계: 프로젝트 폴더 및 파일 생성
- [ ] **폴더 생성**: 홈 디렉토리에서 작업할 폴더를 만듭니다.
      ```bash
      mkdir my-front
      cd my-front
      ```
- [ ] **nginx.conf 생성**: 로컬에 있는 `ec2_setting/nginx.conf` 내용을 복사하세요.
      ```bash
      vi nginx.conf
      # 'i' 눌러서 입력 모드 진입 -> 복사한 내용 붙여넣기 -> 'ESC' -> ':wq' 입력 후 엔터 (저장)
      ```
- [ ] **docker-compose.yml 생성**: 로컬에 있는 `ec2_setting/docker-compose.yml` 내용을 복사하세요.
      ```bash
      vi docker-compose.yml
      # 위와 동일하게 붙여넣기 및 저장
      ```

## 3단계: 컨테이너 실행
- [ ] **실행 명령어**:
      ```bash
      docker-compose up -d
      ```
      (이미지를 자동으로 다운받고 실행합니다.)
- [ ] **실행 확인**:
      ```bash
      docker-compose ps
      ```
      (Status가 `Up` 이어야 합니다.)

## 4단계: 접속 테스트
- [ ] **보안 그룹 확인**: AWS 콘솔에서 해당 인스턴스의 보안 그룹(Security Group)에 **HTTP (80번 포트)**가 열려있는지 확인하세요.
- [ ] **브라우저 접속**: `http://<EC2-공인-IP>` 로 접속하여 화면이 나오는지 확인.

---

### 🚨 문제 발생 시 해결 팁

**1. "502 Bad Gateway"**
- 백엔드 컨테이너가 꺼져 있거나 아직 로딩 중일 수 있습니다.
- 백엔드 연결 설정(`nginx.conf`의 `proxy_pass`)이 틀렸을 수 있습니다.

**2. "Permission denied"**
- 도커 권한 문제입니다. `sudo`를 붙이거나, 1단계의 `usermod` 명령어를 다시 확인하고 재접속하세요.

**3. 코드 수정 후 재배포 할 때**
로컬에서 다시 푸시한 뒤, EC2에서 아래 명령어를 순서대로 입력하세요.
```bash
docker-compose pull    # 최신 이미지 다운로드
docker-compose up -d   # 컨테이너 교체 (무중단은 아님)
```
