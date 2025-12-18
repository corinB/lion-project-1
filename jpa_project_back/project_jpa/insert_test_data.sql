-- ============================================================
-- 테스트 데이터 생성 SQL 스크립트
-- ============================================================
-- 요구사항:
-- - 회원(Member): 50명 (이메일, 비밀번호, 전화번호, 권한 추가)
-- - 상품(Item): 300개 (Book 100, Album 100, Movie 100)
-- - 카테고리(Category): 가격대별, 장르별, 신작 표기 등
-- - 주문(Order): 회원당 5~30건 (랜덤)
-- - 장바구니(Cart): 회원당 1~3건 (랜덤)
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

-- 기존 데이터 삭제
TRUNCATE TABLE carts; -- 추가됨
TRUNCATE TABLE order_items;
TRUNCATE TABLE deliveries;
TRUNCATE TABLE orders;
TRUNCATE TABLE category_maps;
TRUNCATE TABLE categories;
TRUNCATE TABLE books;
TRUNCATE TABLE albums;
TRUNCATE TABLE movies;
TRUNCATE TABLE items;
TRUNCATE TABLE members;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 1. 회원(Member) 데이터 생성 - 50명
-- ============================================================
INSERT INTO members (name, email, password, phone, role, city, street, zip_code, created_at, updated_at) VALUES
('김민수', 'minsu@example.com', '1234', '010-1111-2222', 'USER', '서울', '강남대로 123', '06001', NOW(), NOW()),
('이영희', 'younghee@example.com', '1234', '010-3333-4444', 'USER', '부산', '해운대로 456', '48001', NOW(), NOW()),
('박철수', 'cheolsu@example.com', '1234', '010-5555-6666', 'ADMIN', '대구', '동성로 789', '41001', NOW(), NOW()),
('최지영', 'jiyoung@example.com', '1234', '010-7777-8888', 'USER', '인천', '송도대로 321', '22001', NOW(), NOW()),
('정우진', 'woojin@example.com', '1234', '010-9999-0000', 'USER', '광주', '상무대로 654', '61001', NOW(), NOW()),
('강서연', 'seoyeon@example.com', '1234', '010-1234-5678', 'USER', '대전', '유성대로 987', '34001', NOW(), NOW()),
('윤민호', 'minho@example.com', '1234', '010-8765-4321', 'USER', '울산', '중앙로 147', '44001', NOW(), NOW()),
('임수진', 'sujin@example.com', '1234', '010-2468-1357', 'USER', '세종', '한누리대로 258', '30001', NOW(), NOW()),
('한지훈', 'jihoon@example.com', '1234', '010-1357-2468', 'USER', '경기', '판교로 369', '13494', NOW(), NOW()),
('오세영', 'seyoung@example.com', '1234', '010-9876-5432', 'USER', '강원', '중앙로 741', '24001', NOW(), NOW()),
('서하늘', 'haneul@example.com', '1234', '010-1122-3344', 'USER', '충북', '상당로 852', '28001', NOW(), NOW()),
('권민지', 'minji@example.com', '1234', '010-5566-7788', 'USER', '충남', '백제로 963', '31001', NOW(), NOW()),
('배준혁', 'junhyuk@example.com', '1234', '010-9900-1122', 'USER', '전북', '완산로 159', '54001', NOW(), NOW()),
('노은비', 'eunbi@example.com', '1234', '010-3344-5566', 'USER', '전남', '무안로 753', '58001', NOW(), NOW()),
('홍재민', 'jaemin@example.com', '1234', '010-7788-9900', 'USER', '경북', '첨단로 357', '37001', NOW(), NOW()),
('송유나', 'yuna@example.com', '1234', '010-1212-3434', 'USER', '경남', '중앙대로 951', '51001', NOW(), NOW()),
('안태현', 'taehyun@example.com', '1234', '010-5656-7878', 'USER', '제주', '일주로 486', '63001', NOW(), NOW()),
('황서윤', 'seoyoon@example.com', '1234', '010-9090-1212', 'USER', '서울', '테헤란로 521', '06160', NOW(), NOW()),
('문지호', 'jiho@example.com', '1234', '010-3434-5656', 'USER', '부산', '광안대로 753', '48200', NOW(), NOW()),
('신예린', 'yerin@example.com', '1234', '010-7878-9090', 'USER', '대구', '수성로 159', '42001', NOW(), NOW()),
('유진우', 'jinwoo@example.com', '1234', '010-1111-2222', 'USER', '인천', '청라대로 357', '22700', NOW(), NOW()),
('조아람', 'aram@example.com', '1234', '010-3333-4444', 'USER', '광주', '금남로 753', '61400', NOW(), NOW()),
('장현우', 'hyunwoo@example.com', '1234', '010-5555-6666', 'USER', '대전', '둔산대로 258', '35200', NOW(), NOW()),
('임채원', 'chaewon@example.com', '1234', '010-7777-8888', 'USER', '울산', '태화로 951', '44600', NOW(), NOW()),
('최도윤', 'doyoon@example.com', '1234', '010-9999-0000', 'USER', '세종', '조치원대로 753', '30100', NOW(), NOW()),
('김서현', 'seohyun@example.com', '1234', '010-1234-5678', 'USER', '경기', '분당로 456', '13500', NOW(), NOW()),
('이준서', 'junseo@example.com', '1234', '010-8765-4321', 'USER', '강원', '춘천로 789', '24300', NOW(), NOW()),
('박민재', 'minjae@example.com', '1234', '010-2468-1357', 'USER', '충북', '청주로 321', '28600', NOW(), NOW()),
('정서아', 'seoah@example.com', '1234', '010-1357-2468', 'USER', '충남', '천안대로 654', '31200', NOW(), NOW()),
('강태민', 'taemin@example.com', '1234', '010-9876-5432', 'USER', '전북', '전주로 987', '54800', NOW(), NOW()),
('윤지우', 'jiwoo@example.com', '1234', '010-1122-3344', 'USER', '전남', '목포대로 147', '58700', NOW(), NOW()),
('서준혁', 'junhyuk2@example.com', '1234', '010-5566-7788', 'USER', '경북', '포항로 258', '37700', NOW(), NOW()),
('권예지', 'yeji@example.com', '1234', '010-9900-1122', 'USER', '경남', '창원대로 369', '51500', NOW(), NOW()),
('배성훈', 'sunghoon@example.com', '1234', '010-3344-5566', 'USER', '제주', '서귀포로 741', '63500', NOW(), NOW()),
('노수민', 'sumin@example.com', '1234', '010-7788-9900', 'USER', '서울', '을지로 852', '04500', NOW(), NOW()),
('홍다은', 'daeun@example.com', '1234', '010-1212-3434', 'USER', '부산', '서면로 963', '47100', NOW(), NOW()),
('송지환', 'jihwan@example.com', '1234', '010-5656-7878', 'USER', '대구', '범어로 159', '42100', NOW(), NOW()),
('안유진', 'yujin@example.com', '1234', '010-9090-1212', 'USER', '인천', '구월로 753', '21300', NOW(), NOW()),
('황재원', 'jaewon@example.com', '1234', '010-3434-5656', 'USER', '광주', '충장로 357', '61200', NOW(), NOW()),
('문하윤', 'hayoon@example.com', '1234', '010-7878-9090', 'USER', '대전', '대덕대로 951', '34300', NOW(), NOW()),
('신우석', 'wooseok@example.com', '1234', '010-1111-2222', 'USER', '울산', '삼산로 486', '44700', NOW(), NOW()),
('유채영', 'chaeyoung@example.com', '1234', '010-3333-4444', 'USER', '세종', '나성로 753', '30200', NOW(), NOW()),
('조민성', 'minseong@example.com', '1234', '010-5555-6666', 'USER', '경기', '수원로 159', '16400', NOW(), NOW()),
('장서연', 'seoyeon2@example.com', '1234', '010-7777-8888', 'USER', '강원', '강릉대로 357', '25500', NOW(), NOW()),
('임동현', 'donghyun@example.com', '1234', '010-9999-0000', 'USER', '충북', '충주로 753', '27300', NOW(), NOW()),
('최예은', 'yeeun@example.com', '1234', '010-1234-5678', 'USER', '충남', '공주로 951', '32500', NOW(), NOW()),
('김태양', 'taeyang@example.com', '1234', '010-8765-4321', 'USER', '전북', '익산대로 486', '54600', NOW(), NOW()),
('이별', 'byeol@example.com', '1234', '010-2468-1357', 'USER', '전남', '순천로 753', '57900', NOW(), NOW()),
('박하늘', 'haneul2@example.com', '1234', '010-1357-2468', 'USER', '경북', '구미대로 159', '39100', NOW(), NOW()),
('정바다', 'bada@example.com', '1234', '010-9876-5432', 'USER', '경남', '진주로 357', '52800', NOW(), NOW());

-- ============================================================
-- 2. 상품(Item) 데이터 생성 - 300개
-- ============================================================

-- 2-1. Book 아이템 100개
INSERT INTO items (name, price, stock_quantity, item_type, created_at, updated_at) VALUES
('자바의 정석', 30000, 100, 'BOOK', NOW(), NOW()),
('이펙티브 자바', 36000, 80, 'BOOK', NOW(), NOW()),
('클린 코드', 29000, 120, 'BOOK', NOW(), NOW()),
('리팩토링', 33000, 90, 'BOOK', NOW(), NOW()),
('디자인 패턴', 35000, 70, 'BOOK', NOW(), NOW()),
('스프링 부트 완벽 가이드', 38000, 60, 'BOOK', NOW(), NOW()),
('JPA 프로그래밍', 40000, 85, 'BOOK', NOW(), NOW()),
('토비의 스프링', 45000, 50, 'BOOK', NOW(), NOW()),
('HTTP 완벽 가이드', 42000, 75, 'BOOK', NOW(), NOW()),
('객체지향의 사실과 오해', 28000, 110, 'BOOK', NOW(), NOW()),
('함수형 프로그래밍', 32000, 95, 'BOOK', NOW(), NOW()),
('코틀린 인 액션', 34000, 88, 'BOOK', NOW(), NOW()),
('자바스크립트 완벽 가이드', 39000, 77, 'BOOK', NOW(), NOW()),
('리액트를 다루는 기술', 35000, 92, 'BOOK', NOW(), NOW()),
('Node.js 교과서', 36000, 83, 'BOOK', NOW(), NOW()),
('파이썬 코딩의 기술', 30000, 105, 'BOOK', NOW(), NOW()),
('알고리즘 문제 해결 전략', 48000, 65, 'BOOK', NOW(), NOW()),
('프로그래밍 대회에서 배우는 알고리즘', 35000, 78, 'BOOK', NOW(), NOW()),
('IT 인프라 구조', 42000, 68, 'BOOK', NOW(), NOW()),
('쿠버네티스 완벽 가이드', 45000, 72, 'BOOK', NOW(), NOW()),
('도커 교과서', 38000, 86, 'BOOK', NOW(), NOW()),
('AWS 설계 가이드', 40000, 79, 'BOOK', NOW(), NOW()),
('마이크로서비스 패턴', 43000, 64, 'BOOK', NOW(), NOW()),
('카프카 핵심 가이드', 39000, 81, 'BOOK', NOW(), NOW()),
('Redis 핵심 정리', 32000, 97, 'BOOK', NOW(), NOW()),
('MongoDB 완벽 가이드', 36000, 89, 'BOOK', NOW(), NOW()),
('MySQL 성능 최적화', 38000, 74, 'BOOK', NOW(), NOW()),
('PostgreSQL 실전 가이드', 40000, 71, 'BOOK', NOW(), NOW()),
('SQL 첫걸음', 25000, 115, 'BOOK', NOW(), NOW()),
('데이터베이스 설계와 구축', 35000, 82, 'BOOK', NOW(), NOW()),
('실용주의 프로그래머', 33000, 91, 'BOOK', NOW(), NOW()),
('소프트웨어 장인', 29000, 98, 'BOOK', NOW(), NOW()),
('익스트림 프로그래밍', 31000, 87, 'BOOK', NOW(), NOW()),
('테스트 주도 개발', 28000, 102, 'BOOK', NOW(), NOW()),
('클린 아키텍처', 32000, 93, 'BOOK', NOW(), NOW()),
('도메인 주도 설계', 44000, 66, 'BOOK', NOW(), NOW()),
('DDD Start!', 37000, 76, 'BOOK', NOW(), NOW()),
('마이크로서비스 아키텍처', 41000, 69, 'BOOK', NOW(), NOW()),
('REST API 디자인 룰', 30000, 94, 'BOOK', NOW(), NOW()),
('그래프QL 완벽 가이드', 34000, 84, 'BOOK', NOW(), NOW()),
('헤드 퍼스트 디자인 패턴', 36000, 80, 'BOOK', NOW(), NOW()),
('GoF의 디자인 패턴', 40000, 73, 'BOOK', NOW(), NOW()),
('UML 실전에서는 이것만 쓴다', 28000, 99, 'BOOK', NOW(), NOW()),
('소프트웨어 아키텍처 101', 35000, 85, 'BOOK', NOW(), NOW()),
('클라우드 네이티브 자바', 39000, 75, 'BOOK', NOW(), NOW()),
('스프링 마이크로서비스', 42000, 70, 'BOOK', NOW(), NOW()),
('실전 스프링 5', 37000, 78, 'BOOK', NOW(), NOW()),
('스프링 시큐리티', 40000, 67, 'BOOK', NOW(), NOW()),
('OAuth 2.0 마스터', 35000, 82, 'BOOK', NOW(), NOW()),
('보안 코딩', 33000, 88, 'BOOK', NOW(), NOW()),
('해킹 맛보기', 31000, 92, 'BOOK', NOW(), NOW()),
('네트워크 해킹과 보안', 38000, 74, 'BOOK', NOW(), NOW()),
('리눅스 커널의 이해', 45000, 63, 'BOOK', NOW(), NOW()),
('유닉스의 탄생', 32000, 89, 'BOOK', NOW(), NOW()),
('셸 스크립트 완벽 가이드', 34000, 83, 'BOOK', NOW(), NOW()),
('Git 교과서', 28000, 101, 'BOOK', NOW(), NOW()),
('GitHub 실무 가이드', 30000, 95, 'BOOK', NOW(), NOW()),
('Jenkins 마스터', 36000, 79, 'BOOK', NOW(), NOW()),
('CI/CD 파이프라인', 38000, 76, 'BOOK', NOW(), NOW()),
('DevOps 핸드북', 40000, 72, 'BOOK', NOW(), NOW()),
('SRE 구글 운영의 비밀', 43000, 68, 'BOOK', NOW(), NOW()),
('모니터링의 기술', 35000, 81, 'BOOK', NOW(), NOW()),
('프로메테우스 완벽 가이드', 37000, 77, 'BOOK', NOW(), NOW()),
('그라파나 대시보드', 33000, 86, 'BOOK', NOW(), NOW()),
('엘라스틱서치 실무 가이드', 41000, 71, 'BOOK', NOW(), NOW()),
('로그스태시 활용법', 34000, 84, 'BOOK', NOW(), NOW()),
('키바나 시각화', 32000, 90, 'BOOK', NOW(), NOW()),
('데이터 과학을 위한 파이썬', 36000, 78, 'BOOK', NOW(), NOW()),
('머신러닝 교과서', 42000, 69, 'BOOK', NOW(), NOW()),
('딥러닝 입문', 38000, 75, 'BOOK', NOW(), NOW()),
('인공지능 첫걸음', 30000, 96, 'BOOK', NOW(), NOW()),
('강화학습 기초', 40000, 73, 'BOOK', NOW(), NOW()),
('자연어 처리 바이블', 43000, 67, 'BOOK', NOW(), NOW()),
('컴퓨터 비전 완벽 가이드', 45000, 64, 'BOOK', NOW(), NOW()),
('텐서플로 2 시작하기', 39000, 76, 'BOOK', NOW(), NOW()),
('PyTorch 첫걸음', 37000, 80, 'BOOK', NOW(), NOW()),
('케라스 창시자에게 배우는 딥러닝', 41000, 70, 'BOOK', NOW(), NOW()),
('실전 시계열 분석', 35000, 82, 'BOOK', NOW(), NOW()),
('데이터 시각화 교과서', 33000, 87, 'BOOK', NOW(), NOW()),
('판다스 데이터 분석', 34000, 85, 'BOOK', NOW(), NOW()),
('NumPy 완벽 가이드', 31000, 91, 'BOOK', NOW(), NOW()),
('사이킷런으로 시작하는 머신러닝', 38000, 74, 'BOOK', NOW(), NOW()),
('통계의 힘', 28000, 100, 'BOOK', NOW(), NOW()),
('확률과 통계', 32000, 88, 'BOOK', NOW(), NOW()),
('베이즈 통계학', 36000, 79, 'BOOK', NOW(), NOW()),
('R을 이용한 데이터 분석', 35000, 81, 'BOOK', NOW(), NOW()),
('비즈니스 데이터 과학', 40000, 72, 'BOOK', NOW(), NOW()),
('데이터 리터러시', 29000, 97, 'BOOK', NOW(), NOW()),
('빅데이터 분석 기법', 42000, 68, 'BOOK', NOW(), NOW()),
('하둡 완벽 가이드', 48000, 62, 'BOOK', NOW(), NOW()),
('스파크 완벽 가이드', 46000, 65, 'BOOK', NOW(), NOW()),
('실시간 데이터 처리', 39000, 75, 'BOOK', NOW(), NOW()),
('데이터 엔지니어링', 41000, 71, 'BOOK', NOW(), NOW()),
('ETL 프로세스 설계', 37000, 77, 'BOOK', NOW(), NOW()),
('데이터 웨어하우스 구축', 43000, 66, 'BOOK', NOW(), NOW()),
('데이터 레이크 설계', 40000, 73, 'BOOK', NOW(), NOW()),
('클린 데이터', 33000, 86, 'BOOK', NOW(), NOW());

-- 2-2. Album 아이템 100개
INSERT INTO items (name, price, stock_quantity, item_type, created_at, updated_at) VALUES
('BTS - Love Yourself', 18000, 150, 'ALBUM', NOW(), NOW()),
('BLACKPINK - THE ALBUM', 20000, 130, 'ALBUM', NOW(), NOW()),
('IU - LILAC', 17000, 140, 'ALBUM', NOW(), NOW()),
('EXO - DONT FIGHT THE FEELING', 19000, 120, 'ALBUM', NOW(), NOW()),
('TWICE - FORMULA OF LOVE', 18500, 135, 'ALBUM', NOW(), NOW()),
('NCT 127 - Sticker', 19500, 125, 'ALBUM', NOW(), NOW()),
('Red Velvet - Queendom', 17500, 128, 'ALBUM', NOW(), NOW()),
('Stray Kids - NOEASY', 18000, 132, 'ALBUM', NOW(), NOW()),
('ITZY - GUESS WHO', 17000, 138, 'ALBUM', NOW(), NOW()),
('aespa - Savage', 18500, 145, 'ALBUM', NOW(), NOW()),
('Ed Sheeran - Divide', 22000, 100, 'ALBUM', NOW(), NOW()),
('Taylor Swift - 1989', 23000, 95, 'ALBUM', NOW(), NOW()),
('Adele - 21', 21000, 105, 'ALBUM', NOW(), NOW()),
('The Weeknd - After Hours', 20000, 110, 'ALBUM', NOW(), NOW()),
('Billie Eilish - Happier Than Ever', 21500, 98, 'ALBUM', NOW(), NOW()),
('Olivia Rodrigo - SOUR', 19000, 115, 'ALBUM', NOW(), NOW()),
('Dua Lipa - Future Nostalgia', 20500, 102, 'ALBUM', NOW(), NOW()),
('Post Malone - Hollywood''s Bleeding', 22500, 92, 'ALBUM', NOW(), NOW()),
('Ariana Grande - Positions', 19500, 108, 'ALBUM', NOW(), NOW()),
('Justin Bieber - Justice', 20000, 103, 'ALBUM', NOW(), NOW()),
('Coldplay - Music of the Spheres', 23000, 88, 'ALBUM', NOW(), NOW()),
('Imagine Dragons - Mercury', 21000, 97, 'ALBUM', NOW(), NOW()),
('Maroon 5 - Jordi', 19500, 106, 'ALBUM', NOW(), NOW()),
('Bruno Mars - 24K Magic', 20500, 99, 'ALBUM', NOW(), NOW()),
('Sam Smith - Love Goes', 19000, 112, 'ALBUM', NOW(), NOW()),
('Shawn Mendes - Wonder', 18500, 118, 'ALBUM', NOW(), NOW()),
('Khalid - Free Spirit', 19500, 104, 'ALBUM', NOW(), NOW()),
('The Chainsmokers - World War Joy', 20000, 101, 'ALBUM', NOW(), NOW()),
('Marshmello - Joytime III', 18000, 122, 'ALBUM', NOW(), NOW()),
('David Guetta - 7', 21000, 94, 'ALBUM', NOW(), NOW()),
('Queen - Greatest Hits', 25000, 85, 'ALBUM', NOW(), NOW()),
('The Beatles - Abbey Road', 26000, 78, 'ALBUM', NOW(), NOW()),
('Pink Floyd - The Dark Side of the Moon', 24000, 82, 'ALBUM', NOW(), NOW()),
('Led Zeppelin - IV', 23500, 87, 'ALBUM', NOW(), NOW()),
('AC/DC - Back in Black', 22000, 91, 'ALBUM', NOW(), NOW()),
('Guns N Roses - Appetite for Destruction', 23000, 84, 'ALBUM', NOW(), NOW()),
('Nirvana - Nevermind', 21500, 93, 'ALBUM', NOW(), NOW()),
('Metallica - Master of Puppets', 22500, 86, 'ALBUM', NOW(), NOW()),
('U2 - The Joshua Tree', 23000, 89, 'ALBUM', NOW(), NOW()),
('Radiohead - OK Computer', 24000, 81, 'ALBUM', NOW(), NOW()),
('Miles Davis - Kind of Blue', 27000, 70, 'ALBUM', NOW(), NOW()),
('John Coltrane - A Love Supreme', 26500, 72, 'ALBUM', NOW(), NOW()),
('Bill Evans - Waltz for Debby', 25000, 75, 'ALBUM', NOW(), NOW()),
('Chet Baker - Chet Baker Sings', 24500, 77, 'ALBUM', NOW(), NOW()),
('Ella Fitzgerald - Ella and Louis', 25500, 73, 'ALBUM', NOW(), NOW()),
('Louis Armstrong - What a Wonderful World', 23500, 83, 'ALBUM', NOW(), NOW()),
('Duke Ellington - Ellington at Newport', 24000, 79, 'ALBUM', NOW(), NOW()),
('Charlie Parker - Bird and Diz', 25000, 74, 'ALBUM', NOW(), NOW()),
('Dizzy Gillespie - Groovin High', 24500, 76, 'ALBUM', NOW(), NOW()),
('Thelonious Monk - Brilliant Corners', 26000, 71, 'ALBUM', NOW(), NOW()),
('Mozart - Requiem', 28000, 65, 'ALBUM', NOW(), NOW()),
('Beethoven - Symphony No. 9', 29000, 62, 'ALBUM', NOW(), NOW()),
('Bach - The Well-Tempered Clavier', 27500, 67, 'ALBUM', NOW(), NOW()),
('Chopin - Nocturnes', 26000, 69, 'ALBUM', NOW(), NOW()),
('Vivaldi - The Four Seasons', 25000, 74, 'ALBUM', NOW(), NOW()),
('Tchaikovsky - 1812 Overture', 24500, 76, 'ALBUM', NOW(), NOW()),
('Debussy - Clair de Lune', 25500, 72, 'ALBUM', NOW(), NOW()),
('Brahms - Symphony No. 1', 26500, 68, 'ALBUM', NOW(), NOW()),
('Schubert - Winterreise', 27000, 66, 'ALBUM', NOW(), NOW()),
('Mahler - Symphony No. 5', 28500, 63, 'ALBUM', NOW(), NOW()),
('BTS - Map of the Soul 7', 19000, 142, 'ALBUM', NOW(), NOW()),
('SEVENTEEN - Attacca', 18500, 136, 'ALBUM', NOW(), NOW()),
('GOT7 - Breath of Love', 17500, 129, 'ALBUM', NOW(), NOW()),
('MONSTA X - One Of A Kind', 18000, 133, 'ALBUM', NOW(), NOW()),
('DAY6 - The Book of Us', 17000, 139, 'ALBUM', NOW(), NOW()),
('MAMAMOO - WAW', 18500, 134, 'ALBUM', NOW(), NOW()),
('Oh My Girl - Dear OHMYGIRL', 17500, 137, 'ALBUM', NOW(), NOW()),
('(G)I-DLE - I burn', 18000, 131, 'ALBUM', NOW(), NOW()),
('EVERGLOW - Last Melody', 17000, 141, 'ALBUM', NOW(), NOW()),
('Weeekly - We can', 16500, 146, 'ALBUM', NOW(), NOW()),
('ENHYPEN - DIMENSION DILEMMA', 18500, 127, 'ALBUM', NOW(), NOW()),
('TXT - The Chaos Chapter', 18000, 130, 'ALBUM', NOW(), NOW()),
('ATEEZ - ZERO FEVER', 17500, 135, 'ALBUM', NOW(), NOW()),
('THE BOYZ - THRILL-ING', 18000, 128, 'ALBUM', NOW(), NOW()),
('Stray Kids - ALL IN', 18500, 126, 'ALBUM', NOW(), NOW()),
('TREASURE - THE SECOND STEP', 17500, 132, 'ALBUM', NOW(), NOW()),
('AB6IX - MO COMPLETE', 17000, 138, 'ALBUM', NOW(), NOW()),
('ONEUS - DEVIL', 17500, 134, 'ALBUM', NOW(), NOW()),
('CRAVITY - LIBERTY', 17000, 140, 'ALBUM', NOW(), NOW()),
('VICTON - Chronograph', 17500, 136, 'ALBUM', NOW(), NOW()),
('Kendrick Lamar - DAMN', 22000, 96, 'ALBUM', NOW(), NOW()),
('Drake - Certified Lover Boy', 21500, 100, 'ALBUM', NOW(), NOW()),
('Travis Scott - ASTROWORLD', 23000, 90, 'ALBUM', NOW(), NOW()),
('J. Cole - The Off-Season', 20500, 104, 'ALBUM', NOW(), NOW()),
('Kanye West - Donda', 22500, 93, 'ALBUM', NOW(), NOW()),
('Lil Baby - My Turn', 19500, 110, 'ALBUM', NOW(), NOW()),
('Megan Thee Stallion - Good News', 20000, 107, 'ALBUM', NOW(), NOW()),
('Cardi B - Invasion of Privacy', 21000, 98, 'ALBUM', NOW(), NOW()),
('Eminem - Music to Be Murdered By', 22000, 95, 'ALBUM', NOW(), NOW()),
('Nicki Minaj - Queen', 20500, 102, 'ALBUM', NOW(), NOW()),
('Frank Ocean - Blonde', 24000, 86, 'ALBUM', NOW(), NOW()),
('SZA - SOS', 21000, 99, 'ALBUM', NOW(), NOW()),
('The Weeknd - Starboy', 20500, 103, 'ALBUM', NOW(), NOW()),
('H.E.R. - Back of My Mind', 19500, 109, 'ALBUM', NOW(), NOW()),
('Anderson .Paak - Oxnard', 20000, 105, 'ALBUM', NOW(), NOW()),
('Tyler, The Creator - CALL ME IF YOU GET LOST', 21500, 97, 'ALBUM', NOW(), NOW()),
('Mac Miller - Circles', 22000, 94, 'ALBUM', NOW(), NOW()),
('Childish Gambino - 3.15.20', 20500, 101, 'ALBUM', NOW(), NOW());

-- 2-3. Movie 아이템 100개
INSERT INTO items (name, price, stock_quantity, item_type, created_at, updated_at) VALUES
('기생충 4K UHD', 35000, 90, 'MOVIE', NOW(), NOW()),
('미나리 블루레이', 32000, 95, 'MOVIE', NOW(), NOW()),
('부산행 스틸북', 38000, 85, 'MOVIE', NOW(), NOW()),
('신과 함께 죄와 벌', 30000, 100, 'MOVIE', NOW(), NOW()),
('극한직업 DVD', 25000, 110, 'MOVIE', NOW(), NOW()),
('명량 블루레이', 33000, 88, 'MOVIE', NOW(), NOW()),
('베테랑 스페셜 에디션', 31000, 92, 'MOVIE', NOW(), NOW()),
('국제시장 DVD', 27000, 105, 'MOVIE', NOW(), NOW()),
('암살 블루레이', 34000, 86, 'MOVIE', NOW(), NOW()),
('택시운전사 4K', 36000, 82, 'MOVIE', NOW(), NOW()),
('Avengers Endgame 4K', 45000, 75, 'MOVIE', NOW(), NOW()),
('The Dark Knight Trilogy', 55000, 60, 'MOVIE', NOW(), NOW()),
('Inception 4K UHD', 40000, 80, 'MOVIE', NOW(), NOW()),
('Interstellar 블루레이', 38000, 83, 'MOVIE', NOW(), NOW()),
('The Matrix Trilogy 4K', 60000, 55, 'MOVIE', NOW(), NOW()),
('The Lord of the Rings 4K', 85000, 45, 'MOVIE', NOW(), NOW()),
('Star Wars Complete Saga', 95000, 40, 'MOVIE', NOW(), NOW()),
('Harry Potter Complete 4K', 120000, 35, 'MOVIE', NOW(), NOW()),
('Titanic 25th Anniversary', 42000, 72, 'MOVIE', NOW(), NOW()),
('The Godfather Trilogy', 65000, 52, 'MOVIE', NOW(), NOW()),
('Pulp Fiction 블루레이', 35000, 87, 'MOVIE', NOW(), NOW()),
('Fight Club 4K', 38000, 84, 'MOVIE', NOW(), NOW()),
('Forrest Gump 블루레이', 33000, 91, 'MOVIE', NOW(), NOW()),
('The Shawshank Redemption 4K', 37000, 85, 'MOVIE', NOW(), NOW()),
('Goodfellas 블루레이', 34000, 88, 'MOVIE', NOW(), NOW()),
('The Silence of the Lambs', 32000, 93, 'MOVIE', NOW(), NOW()),
('Se7en 블루레이', 33000, 90, 'MOVIE', NOW(), NOW()),
('The Departed 4K', 39000, 81, 'MOVIE', NOW(), NOW()),
('Casino 블루레이', 36000, 83, 'MOVIE', NOW(), NOW()),
('Heat 4K UHD', 41000, 78, 'MOVIE', NOW(), NOW()),
('Spider-Man No Way Home 4K', 43000, 76, 'MOVIE', NOW(), NOW()),
('Doctor Strange 블루레이', 37000, 84, 'MOVIE', NOW(), NOW()),
('Black Panther 4K', 40000, 79, 'MOVIE', NOW(), NOW()),
('Thor Ragnarok 블루레이', 35000, 86, 'MOVIE', NOW(), NOW()),
('Guardians of the Galaxy 4K', 42000, 74, 'MOVIE', NOW(), NOW()),
('Iron Man Trilogy', 58000, 58, 'MOVIE', NOW(), NOW()),
('Captain America Trilogy', 56000, 61, 'MOVIE', NOW(), NOW()),
('The Avengers 4K', 39000, 82, 'MOVIE', NOW(), NOW()),
('Ant-Man and The Wasp', 36000, 85, 'MOVIE', NOW(), NOW()),
('Eternals 블루레이', 38000, 81, 'MOVIE', NOW(), NOW()),
('Jurassic World Dominion 4K', 44000, 73, 'MOVIE', NOW(), NOW()),
('Jurassic Park Trilogy', 62000, 56, 'MOVIE', NOW(), NOW()),
('Fast and Furious 9 4K', 42000, 75, 'MOVIE', NOW(), NOW()),
('Mission Impossible Fallout', 37000, 83, 'MOVIE', NOW(), NOW()),
('Top Gun Maverick 4K', 46000, 70, 'MOVIE', NOW(), NOW()),
('The Batman 4K UHD', 48000, 68, 'MOVIE', NOW(), NOW()),
('Joker 블루레이', 35000, 89, 'MOVIE', NOW(), NOW()),
('Wonder Woman 1984', 36000, 84, 'MOVIE', NOW(), NOW()),
('Aquaman 4K', 39000, 80, 'MOVIE', NOW(), NOW()),
('Shazam 블루레이', 33000, 92, 'MOVIE', NOW(), NOW()),
('공동경비구역 JSA', 29000, 98, 'MOVIE', NOW(), NOW()),
('올드보이 리마스터링', 31000, 94, 'MOVIE', NOW(), NOW()),
('살인의 추억 블루레이', 34000, 87, 'MOVIE', NOW(), NOW()),
('괴물 스페셜 에디션', 32000, 90, 'MOVIE', NOW(), NOW()),
('마더 DVD', 26000, 103, 'MOVIE', NOW(), NOW()),
('박쥐 블루레이', 30000, 96, 'MOVIE', NOW(), NOW()),
('아가씨 4K', 37000, 82, 'MOVIE', NOW(), NOW()),
('곡성 블루레이', 33000, 89, 'MOVIE', NOW(), NOW()),
('황해 DVD', 28000, 101, 'MOVIE', NOW(), NOW()),
('추격자 블루레이', 31000, 93, 'MOVIE', NOW(), NOW()),
('Dune 4K UHD', 47000, 69, 'MOVIE', NOW(), NOW()),
('Blade Runner 2049 4K', 42000, 76, 'MOVIE', NOW(), NOW()),
('Mad Max Fury Road 4K', 40000, 78, 'MOVIE', NOW(), NOW()),
('Arrival 블루레이', 34000, 88, 'MOVIE', NOW(), NOW()),
('Gravity 4K', 38000, 81, 'MOVIE', NOW(), NOW()),
('The Martian 블루레이', 35000, 85, 'MOVIE', NOW(), NOW()),
('Ad Astra 4K', 37000, 83, 'MOVIE', NOW(), NOW()),
('1917 블루레이', 36000, 84, 'MOVIE', NOW(), NOW()),
('Dunkirk 4K UHD', 41000, 77, 'MOVIE', NOW(), NOW()),
('Saving Private Ryan 4K', 43000, 74, 'MOVIE', NOW(), NOW()),
('La La Land 블루레이', 33000, 91, 'MOVIE', NOW(), NOW()),
('Whiplash DVD', 28000, 99, 'MOVIE', NOW(), NOW()),
('The Grand Budapest Hotel', 32000, 92, 'MOVIE', NOW(), NOW()),
('Moonlight 블루레이', 30000, 95, 'MOVIE', NOW(), NOW()),
('Call Me by Your Name', 31000, 94, 'MOVIE', NOW(), NOW()),
('Portrait of a Lady on Fire', 33000, 90, 'MOVIE', NOW(), NOW()),
('Little Women 블루레이', 34000, 87, 'MOVIE', NOW(), NOW()),
('The Shape of Water 4K', 37000, 82, 'MOVIE', NOW(), NOW()),
('Three Billboards 블루레이', 32000, 91, 'MOVIE', NOW(), NOW()),
('Nomadland DVD', 29000, 97, 'MOVIE', NOW(), NOW()),
('Toy Story 4 4K', 39000, 79, 'MOVIE', NOW(), NOW()),
('Frozen 2 블루레이', 36000, 83, 'MOVIE', NOW(), NOW()),
('Soul 4K UHD', 38000, 80, 'MOVIE', NOW(), NOW()),
('Coco 블루레이', 35000, 86, 'MOVIE', NOW(), NOW()),
('Inside Out DVD', 30000, 96, 'MOVIE', NOW(), NOW()),
('Up 블루레이', 32000, 92, 'MOVIE', NOW(), NOW()),
('WALL-E 4K', 37000, 81, 'MOVIE', NOW(), NOW()),
('Finding Nemo 블루레이', 33000, 89, 'MOVIE', NOW(), NOW()),
('The Incredibles 2 4K', 40000, 78, 'MOVIE', NOW(), NOW()),
('Ratatouille 블루레이', 31000, 93, 'MOVIE', NOW(), NOW()),
('Spider-Man Into the Spider-Verse 4K', 41000, 77, 'MOVIE', NOW(), NOW()),
('Encanto 블루레이', 35000, 85, 'MOVIE', NOW(), NOW()),
('Moana 4K', 37000, 82, 'MOVIE', NOW(), NOW()),
('Zootopia 블루레이', 33000, 90, 'MOVIE', NOW(), NOW()),
('Big Hero 6 DVD', 29000, 98, 'MOVIE', NOW(), NOW()),
('Tangled 블루레이', 32000, 91, 'MOVIE', NOW(), NOW()),
('The Lion King 2019 4K', 39000, 79, 'MOVIE', NOW(), NOW());

-- 2-4. Book, Album, Movie 상세 정보 입력
-- Books 상세 정보
INSERT INTO books (item_id, author, isbn)
SELECT
    i.item_id,
    CASE
        WHEN i.item_id = 1 THEN '남궁성'
        WHEN i.item_id = 2 THEN '조슈아 블로크'
        WHEN i.item_id = 3 THEN '로버트 C. 마틴'
        WHEN i.item_id = 4 THEN '마틴 파울러'
        WHEN i.item_id = 5 THEN 'GoF'
        WHEN i.item_id = 6 THEN '정인경'
        WHEN i.item_id = 7 THEN '김영한'
        WHEN i.item_id = 8 THEN '이일민'
        WHEN i.item_id = 9 THEN 'David Gourley'
        WHEN i.item_id = 10 THEN '조영호'
        ELSE CONCAT('Author', i.item_id)
    END AS author,
    CONCAT('978-', LPAD(i.item_id, 10, '0')) AS isbn
FROM items i
WHERE i.item_type = 'BOOK';

-- Albums 상세 정보
INSERT INTO albums (item_id, artist, etc)
SELECT
    i.item_id,
    CASE
        WHEN i.name LIKE '%BTS%' THEN 'BTS'
        WHEN i.name LIKE '%BLACKPINK%' THEN 'BLACKPINK'
        WHEN i.name LIKE '%IU%' THEN 'IU'
        WHEN i.name LIKE '%EXO%' THEN 'EXO'
        WHEN i.name LIKE '%TWICE%' THEN 'TWICE'
        WHEN i.name LIKE '%Ed Sheeran%' THEN 'Ed Sheeran'
        WHEN i.name LIKE '%Taylor Swift%' THEN 'Taylor Swift'
        WHEN i.name LIKE '%Adele%' THEN 'Adele'
        WHEN i.name LIKE '%Queen%' THEN 'Queen'
        WHEN i.name LIKE '%Beatles%' THEN 'The Beatles'
        WHEN i.name LIKE '%Mozart%' THEN 'Wolfgang Amadeus Mozart'
        WHEN i.name LIKE '%Beethoven%' THEN 'Ludwig van Beethoven'
        WHEN i.name LIKE '%Bach%' THEN 'Johann Sebastian Bach'
        ELSE CONCAT('Artist', i.item_id - 100)
    END AS artist,
    '정규앨범' AS etc
FROM items i
WHERE i.item_type = 'ALBUM';

-- Movies 상세 정보
INSERT INTO movies (item_id, director, actor)
SELECT
    i.item_id,
    CASE
        WHEN i.name LIKE '%기생충%' THEN '봉준호'
        WHEN i.name LIKE '%미나리%' THEN '정이삭'
        WHEN i.name LIKE '%부산행%' THEN '연상호'
        WHEN i.name LIKE '%Avengers%' THEN 'Russo Brothers'
        WHEN i.name LIKE '%Dark Knight%' THEN 'Christopher Nolan'
        WHEN i.name LIKE '%Inception%' THEN 'Christopher Nolan'
        WHEN i.name LIKE '%Interstellar%' THEN 'Christopher Nolan'
        WHEN i.name LIKE '%Matrix%' THEN 'Wachowski'
        WHEN i.name LIKE '%Lord of the Rings%' THEN 'Peter Jackson'
        WHEN i.name LIKE '%Star Wars%' THEN 'George Lucas'
        ELSE CONCAT('Director', i.item_id - 200)
    END AS director,
    CASE
        WHEN i.name LIKE '%기생충%' THEN '송강호, 이선균'
        WHEN i.name LIKE '%미나리%' THEN '스티븐 연, 윤여정'
        WHEN i.name LIKE '%부산행%' THEN '공유, 마동석'
        WHEN i.name LIKE '%Avengers%' THEN 'Robert Downey Jr.'
        WHEN i.name LIKE '%Dark Knight%' THEN 'Christian Bale'
        WHEN i.name LIKE '%Inception%' THEN 'Leonardo DiCaprio'
        WHEN i.name LIKE '%Interstellar%' THEN 'Matthew McConaughey'
        WHEN i.name LIKE '%Matrix%' THEN 'Keanu Reeves'
        ELSE 'Various'
    END AS actor
FROM items i
WHERE i.item_type = 'MOVIE';

-- ============================================================
-- 3. 카테고리(Category) 데이터 생성
-- ============================================================
INSERT INTO categories (name, created_at, updated_at) VALUES
-- 가격대별 카테고리
('10000원 이하', NOW(), NOW()),
('10000-20000원', NOW(), NOW()),
('20000-30000원', NOW(), NOW()),
('30000-40000원', NOW(), NOW()),
('40000원 이상', NOW(), NOW()),
-- 도서 장르
('프로그래밍', NOW(), NOW()),
('알고리즘', NOW(), NOW()),
('데이터베이스', NOW(), NOW()),
('인프라', NOW(), NOW()),
('아키텍처', NOW(), NOW()),
('보안', NOW(), NOW()),
('데이터과학', NOW(), NOW()),
-- 음반 장르
('K-POP', NOW(), NOW()),
('팝', NOW(), NOW()),
('록', NOW(), NOW()),
('재즈', NOW(), NOW()),
('클래식', NOW(), NOW()),
('힙합', NOW(), NOW()),
-- 영화 장르
('한국영화', NOW(), NOW()),
('액션', NOW(), NOW()),
('SF', NOW(), NOW()),
('드라마', NOW(), NOW()),
('애니메이션', NOW(), NOW()),
-- 기타
('신작', NOW(), NOW()),
('베스트셀러', NOW(), NOW()),
('스페셜에디션', NOW(), NOW()),
('4K UHD', NOW(), NOW()),
('블루레이', NOW(), NOW());

-- ============================================================
-- 4. 카테고리 매핑(CategoryMap) 데이터 생성
-- ============================================================

-- 가격대별 매핑 (모든 상품)
-- 10000원 이하
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 1, item_id, NOW(), NOW()
FROM items
WHERE price < 10000;

-- 10000-20000원
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 2, item_id, NOW(), NOW()
FROM items
WHERE price >= 10000 AND price < 20000;

-- 20000-30000원
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 3, item_id, NOW(), NOW()
FROM items
WHERE price >= 20000 AND price < 30000;

-- 30000-40000원
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 4, item_id, NOW(), NOW()
FROM items
WHERE price >= 30000 AND price < 40000;

-- 40000원 이상
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 5, item_id, NOW(), NOW()
FROM items
WHERE price >= 40000;

-- 도서 장르 매핑
-- 프로그래밍 (1-60번 도서)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 6, item_id, NOW(), NOW()
FROM items
WHERE item_type = 'BOOK' AND item_id BETWEEN 1 AND 60;

-- 알고리즘 (17-18번 도서)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 7, item_id, NOW(), NOW()
FROM items
WHERE item_id IN (17, 18);

-- 데이터베이스 (25-30번 도서)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 8, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 25 AND 30;

-- 인프라 (19-24번, 53-60번 도서)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 9, item_id, NOW(), NOW()
FROM items
WHERE (item_id BETWEEN 19 AND 24) OR (item_id BETWEEN 53 AND 60);

-- 아키텍처 (31-50번 도서)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 10, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 31 AND 50;

-- 보안 (48-52번 도서)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 11, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 48 AND 52;

-- 데이터과학 (68-100번 도서)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 12, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 68 AND 100;

-- 음반 장르 매핑
-- K-POP (101-110, 161-180번 앨범)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 13, item_id, NOW(), NOW()
FROM items
WHERE (item_id BETWEEN 101 AND 110) OR (item_id BETWEEN 161 AND 180);

-- 팝 (111-130번 앨범)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 14, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 111 AND 130;

-- 록 (131-140번 앨범)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 15, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 131 AND 140;

-- 재즈 (141-150번 앨범)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 16, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 141 AND 150;

-- 클래식 (151-160번 앨범)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 17, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 151 AND 160;

-- 힙합 (181-200번 앨범)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 18, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 181 AND 200;

-- 영화 장르 매핑
-- 한국영화 (201-210, 250-260번 영화)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 19, item_id, NOW(), NOW()
FROM items
WHERE (item_id BETWEEN 201 AND 210) OR (item_id BETWEEN 250 AND 260);

-- 액션 (211-230번 영화)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 20, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 211 AND 230;

-- SF (261-270번 영화)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 21, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 261 AND 270;

-- 드라마 (271-280번 영화)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 22, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 271 AND 280;

-- 애니메이션 (281-300번 영화)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 23, item_id, NOW(), NOW()
FROM items
WHERE item_id BETWEEN 281 AND 300;

-- 신작 (최근 10개씩)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 24, item_id, NOW(), NOW()
FROM items
WHERE item_id IN (91, 92, 93, 94, 95, 96, 97, 98, 99, 100,  -- Books
                  191, 192, 193, 194, 195, 196, 197, 198, 199, 200,  -- Albums
                  291, 292, 293, 294, 295, 296, 297, 298, 299, 300);  -- Movies

-- 베스트셀러 (높은 가격 상품)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 25, item_id, NOW(), NOW()
FROM items
WHERE price >= 40000;

-- 스페셜에디션 (일부 영화)
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 26, item_id, NOW(), NOW()
FROM items
WHERE item_type = 'MOVIE' AND (item_id % 10 = 7);

-- 4K UHD
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 27, item_id, NOW(), NOW()
FROM items
WHERE item_type = 'MOVIE' AND name LIKE '%4K%';

-- 블루레이
INSERT INTO category_maps (category_id, item_id, created_at, updated_at)
SELECT 28, item_id, NOW(), NOW()
FROM items
WHERE item_type = 'MOVIE' AND name LIKE '%블루레이%';

-- ============================================================
-- 5. 주문(Order), 배송(Delivery), 주문상품(OrderItem) 데이터 생성
-- ============================================================
-- 각 회원당 5~30건의 주문 생성 (랜덤)
-- ============================================================

DELIMITER $$

DROP PROCEDURE IF EXISTS generate_orders$$

CREATE PROCEDURE generate_orders()
BEGIN
    DECLARE member_idx BIGINT DEFAULT 1;
    DECLARE max_member_id BIGINT;
    DECLARE order_count INT;
    DECLARE order_idx INT;
    DECLARE order_id BIGINT;
    DECLARE item_count INT;
    DECLARE item_idx INT;
    DECLARE random_item_id BIGINT;
    DECLARE random_quantity INT;
    DECLARE random_price INT;
    DECLARE random_status VARCHAR(20);
    DECLARE random_delivery_status VARCHAR(20);
    DECLARE random_city VARCHAR(50);
    DECLARE random_street VARCHAR(100);
    DECLARE random_zipcode VARCHAR(10);
    DECLARE cart_count INT;
    DECLARE cart_idx INT;

    -- 최대 회원 ID 조회
    SELECT MAX(member_id) INTO max_member_id FROM members;

    -- 각 회원마다 반복
    WHILE member_idx <= max_member_id DO
        -- 5-1. 랜덤 주문 생성 (5~30)
        SET order_count = 5 + FLOOR(RAND() * 26);
        SET order_idx = 1;

        WHILE order_idx <= order_count DO
            -- 랜덤 주문 상태
            SET random_status = ELT(1 + FLOOR(RAND() * 3), 'ORDERED', 'DELIVERED', 'CANCELLED');

            -- 주문 생성 (order_id는 AUTO_INCREMENT)
            INSERT INTO orders (member_id, status, created_at, updated_at)
            VALUES (
                member_idx,
                random_status,
                DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 365) DAY),
                NOW()
            );

            SET order_id = LAST_INSERT_ID();

            -- 랜덤 배송 상태 (수정됨)
            IF random_status = 'DELIVERED' THEN
                SET random_delivery_status = 'COMPLETED';
            ELSEIF random_status = 'ORDERED' THEN
                SET random_delivery_status = ELT(1 + FLOOR(RAND() * 2), 'READY', 'IN_PROGRESS');
            ELSE
                SET random_delivery_status = 'CANCELLED'; -- CANCELLED 추가
            END IF;

            -- 랜덤 배송지
            SET random_city = ELT(1 + FLOOR(RAND() * 5), '서울', '부산', '대구', '인천', '광주');
            SET random_street = CONCAT(ELT(1 + FLOOR(RAND() * 5), '강남대로', '해운대로', '동성로', '송도대로', '상무대로'), ' ', FLOOR(100 + RAND() * 900));
            SET random_zipcode = CONCAT(FLOOR(10000 + RAND() * 90000));

            -- 배송 정보 생성
            INSERT INTO deliveries (order_id, city, street, zip_code, status, created_at, updated_at)
            VALUES (
                order_id,
                random_city,
                random_street,
                random_zipcode,
                random_delivery_status,
                NOW(),
                NOW()
            );

            -- 주문 상품 개수 (1~5개)
            SET item_count = 1 + FLOOR(RAND() * 5);
            SET item_idx = 1;

            -- 각 주문에 랜덤 상품 추가
            WHILE item_idx <= item_count DO
                SELECT item_id, price
                INTO random_item_id, random_price
                FROM items
                ORDER BY RAND()
                LIMIT 1;

                SET random_quantity = 1 + FLOOR(RAND() * 5);

                INSERT INTO order_items (order_id, item_id, quantity, price, created_at, updated_at)
                VALUES (
                    order_id,
                    random_item_id,
                    random_quantity,
                    random_price,
                    NOW(),
                    NOW()
                );

                SET item_idx = item_idx + 1;
            END WHILE;

            SET order_idx = order_idx + 1;
        END WHILE;

        -- 5-2. 장바구니(Cart) 데이터 생성 (회원당 1~3개)
        SET cart_count = 1 + FLOOR(RAND() * 3);
        SET cart_idx = 1;

        WHILE cart_idx <= cart_count DO
            SELECT item_id INTO random_item_id FROM items ORDER BY RAND() LIMIT 1;
            SET random_quantity = 1 + FLOOR(RAND() * 3);

            INSERT INTO carts (member_id, item_id, quantity, created_at, updated_at)
            VALUES (
                member_idx,
                random_item_id,
                random_quantity,
                NOW(),
                NOW()
            );
            SET cart_idx = cart_idx + 1;
        END WHILE;

        SET member_idx = member_idx + 1;
    END WHILE;
END$$

DELIMITER ;

-- 프로시저 실행
CALL generate_orders();

-- 프로시저 삭제
DROP PROCEDURE IF EXISTS generate_orders;

-- ============================================================
-- 데이터 생성 완료
-- ============================================================
SELECT 'Members' AS 테이블, COUNT(*) AS 개수 FROM members
UNION ALL
SELECT 'Items', COUNT(*) FROM items
UNION ALL
SELECT 'Books', COUNT(*) FROM books
UNION ALL
SELECT 'Albums', COUNT(*) FROM albums
UNION ALL
SELECT 'Movies', COUNT(*) FROM movies
UNION ALL
SELECT 'Categories', COUNT(*) FROM categories
UNION ALL
SELECT 'CategoryMaps', COUNT(*) FROM category_maps
UNION ALL
SELECT 'Orders', COUNT(*) FROM orders
UNION ALL
SELECT 'Deliveries', COUNT(*) FROM deliveries
UNION ALL
SELECT 'OrderItems', COUNT(*) FROM order_items
UNION ALL
SELECT 'Carts', COUNT(*) FROM carts;