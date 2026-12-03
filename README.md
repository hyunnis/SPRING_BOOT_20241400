<div align="center">
<br><br>

## 자바웹프로그래밍(2) 수업 실습 정리 💘
> 학과 : 미디어소프트웨어학과
> 학번 : 20241400
> 이름 : 이서현

</div>
---

## project introduce 
자바웹프로그래밍(2) 수업으로, 전반적으로 포트폴리오 웹 사이트 제작을 하였습니다.

---
# 💗 Weekly Study Log

## 2주차 수업 내용 (1주차는 OT 진행)
### 개발 환경 및 스트링 부트 준비
- Extension Pack for Java, Spring Boot Extension Pack 설치
- Spring Initializr: Create a Maven Project...
- S/W 모듈 선택하여 폴더 생성 후 지정 
<div align ="center">
    <img width="50%" src="./demo/projectimg/2주차_1.png">
</div>
<br>

### 자바 클래스 파일
- DemoApplication을 열어 어노테이션을 통해 자동 설정
<div align ="center">
    <img width="50%" src="./demo/projectimg/2주차_2.png">
</div>
<br>
- localhost:8080을 실행하여 웹사이트 open
<br>

### Thymeleaf?
- HTML 기반 템플릿 엔진으로, html lang="en" xmlns:th="http://www.thymeleaf.org" 으로 선언한다.
- 메인화면 index.html의 위치 
<br>

### DemoController 내용 작성
<div align ="center">
    <img width="50%" src="./demo/projectimg/2주차_3.png">
</div>
<br>


## 3주차 수업
### 포트폴리오 웹 사이트 제작
- 기존 index.html 사본 복사 후 교수님이 올려주신 파일을 다운받아 index,html으로 덮어씌운다.
- resource > static 폴더 생성, css/js/images/fonts 전체를 옮긴다.
- 최상단 선언에 내부 컨테이너에서 리턴시 thymeleal을 데이터 출력시 반드시 상단에 아래 코드를 표기한다.
- html xmlns:th="http://www.thymeleaf.org"
- URL 출력 방식? @{...} 컨텍스트 경로를 자동으로 반영함
<div align ="center">
    <img width="50%" src="./demo/projectimg/3주차_1.png">
</div>
<br>

## 3주차 연습문제 !
### 1번. 프로필 수정하기
- 각각 ux/ui, 웹디자인, 멀티미디어, 자바스크립트로 변경
- 아이콘 이모지는 점점 편지가 열리는 단계적 이모지로 변경
<div align ="center">
    <img width="50%" src="./demo/projectimg/3주차_2.png">
</div>

## 2번. 성능 확인 - 원인 분석
- 1/ lighthouse 성능 분석
<div align ="center">
    <img width="50%" src="./demo/projectimg/3주차_3.png">
</div>
<div align ="center">
    <img width="50%" src="./demo/projectimg/3주차_4.png">
</div>
    - PC : 86점 // 모바일 : 69점
- 2/ 왜 PC/모바일 성능에 차이가 있을까?
<div align ="center">
    <img width="50%" src="./demo/projectimg/3주차_5.png">
</div>
- Improve image delivery (이미지 최적화 부족)
    - 이미지 리소스가 최적화되지 않아 불필요한 데이터 전송이 발생.
    - 이미지 압축 및 WebP 형식 적용 등을 통한 개선 필요
- Render-blocking requests (렌더링 차단 요청)
    - CSS 및 JavaScript 등의 리소스가 웹페이지의 초기 렌더링을 지연시키는 문제


## 4주차 수업
### 데이터베이스 연동 (온라인 수업)
- pom.xml에서 주석 처리 했던 부분을 다시 해제한다.
<div align ="center">
    <img width="50%" src="./demo/projectimg/4주차_1.png">
</div>
<br>
- 데이터베이스 연동으로 MYSQL을 설치 및 연결한다
- 저는 맥 사용자라 Docker 설치 후 터미널로 Mysql 설치 및 연동 진행하였습니다.
- create database spring; / flush privileges; 설치하여 데이터 베이스 생성
- 확장 : mysql 검색 후에 설치. 데이터 베이스 이름 : spring으로 설정함
<div align ="center">
    <img width="50%" src="./demo/projectimg/4주차_2.png">
</div>
<div align ="center">
    <img width="50%" src="./demo/projectimg/4주차_3.png">
</div>
<br>

### 구조 변경
- 단일 폴더에서 패키지 세분화로 분리하기 위해 내부 구조 변경
- M : model or domain 폴더
- V : view, 기존 templates 폴더
- C : controller 폴더
- Service : service 폴더 
- Repository : repository 폴더
- 계층 별로 controller / model > service, repository, domain 폴더 총 5개 생성
<div align ="center">
    <img width="50%" src="./demo/projectimg/4주차_4.png">
</div>
<br>

### 4주차 연습문제!
- 테이블 리스트 출력하기
    - testdb.java에서 코드를 수정함
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_5.png">
</div>
<br>
    - spring.sql 파일 코드 수정하기
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_6.png">
</div>
<br>

## 5주차 수업
### 의존성 모듈 추가
- pom.xml 파일 열어서 의존성 추가한다.
- spring-boot-starter-security : 로그인과 보안을 담당하는 기능 삽입
- admin : 관리자만 접근 가능 / mypage : 로그인한 사용자만 접근 가능
- thymeleaf-extras-springsecurity6 : Thymeleaf HTML에서 로그인/권한 정보를 활용하여 접근
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_1.png">
</div>
<br>

### 보안 설정 - SecurityConfig
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_2.png">
</div>
<br>
- config > SecurityConfig 생성
- @Bean : 가입·로그인에서 암호 알고리즘 : 같은 BCrypt 사용
- permitAll() :누구나 접근 가능하게 (메인, 상세, 로그인, 가입)
- defaultSuccessUrl : 성공 시 메인 index 화면
- failureUrl : 실패 시 에러 파라미터

### 요청 페이지 - 컨트롤러
- controller > MemberController 생성
- 메인 우측 상단에 로그인 버튼 확인
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_3.png">
</div>
<br>

### 회원 리포지토리 생성
- repository > MemberRepository 생성
- findByUsername

### 로그인 연결 - UserDetailsService
- 시큐리티에 회원 조회 방법 제공
- 회원가입 후 로그인하면 오른쪽 상단에 "로그아웃" 칸으로 바뀜
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_5.png">
</div>
<br>
- 로그아웃시, 로그아웃 되었다는 화면 나타남
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_6.png">
</div>
<br>


### 5주차 연습문제 !
- 로그인 상태 유지 (remember-me)
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_7.png">
</div>
    - name="remember-me"가 SecurityConfig.java의 .remeberMe() 설정과 연결됨
<br>
    - MemberService.java에서 비밀번호 확인 검증 코드 입력
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_9.png">
</div>
<br>  
    - signup.html에서 오류 메시지 출력
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_8.png">
</div>

- 비밀번호 확인 검증
<div align ="center">
    <img width="50%" src="./demo/projectimg/5주차_10.png">
</div>


## 6주차 수업
### 오늘의 작성 파일
- AdminController : 관리자 전용 컨트롤러 (신규)
- SecurityConfig : URL 권한 규칙, 메서드 보안 ON
- MemberController : /mypage 추가
- MemberService : 조회 · 권한 변경 · 삭제 추가

### MemberService와 MemberController에 회원 조회 및 정보 페이지 코드 수정
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_1.png">
</div>
- pincipal : 파라미터에 적기만 하면 로그인 사용자를 넣어준다
- 내부 동작에서는 ROLE_을 자동으로 붙여 비교하기 때문에 "ROLE_ADMIN"은 오류, "ADMIN"으로 입력

### 관리자 계정 만들기
- admin/1234
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_2.png">
</div>
<br>
- AdminController.java 생성 -> findAll() 추가
    - 관리자 메뉴 클릭하면 회원 목록이 뜬다
    - AdminController.java에서 권한 변경 및 회원 삭제 추가
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_4.png">
</div>
    - 회원 목록 및 권한 변경 확인
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_3.png">
</div>
<br>
    - 회원 삭제 확인
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_5.png">
</div>

### URL 권한 규칙 추가
- 일반 USER는 접근 권한 없음 "403" 페이지가 뜬다!
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_6.png">
</div>
<br>
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_7.png">
</div>

### 6주차 연습문제 !
- 관리자 본인 보호
    - changeRole, deleteMemebr에서 대상이 본인이면 거부
    - MemberService.java 코드 추가
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_8.png">
</div>
<br>
    - 저장 후 변경 시도하면 "자기 자신의 권한 변경·삭제는 할 수 없습니다."라는 팝업이 나온다!
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_9.png">
</div>
<br>

- 매니저(Manager) 권한 추가
    - /testdb는 Admin, Manager만
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_10.png">
</div>
<br>
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_11.png">
</div>
<br>
- 추가도전 : 회원목록 메뉴도 USER에게 숨기기
    - index.html 코드 수정
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_12.png">
</div>
<br>
<div align ="center">
    <img width="50%" src="./demo/projectimg/6주차_13.png">
</div>
<br>
`- 회원 목록이 USER에서는 안보이게 된다!

## 7주차 수업
### 오늘의 실습 순서
- 지난주 회원 관리 기능을 JSON API 로 바꿔 본다
    - 단계 1 : 첫 API 를 만들어 JSON 응답 확인
    - 단계 2 · 3 : 내 정보 API 만들기 (문제 ① 비밀번호 노출)
    - 단계 4 : Postman 으로 호출하기 (문제 ② 로그인 화면 응답)
    - 단계 5~7 : 관리자 API 만들기 (조회 → 등록 → 변경·삭제)
    - 단계 8 : 제공 화면에 우리 API 연결하기
### 내 정보 API
<div align ="center">
    <img width="50%" src="./demo/projectimg/7주차_2.png">
</div>
<br>
- 로그인하고 /api/me 들어가면 비밀번호(해시)가 그대로 보임
- 해결 방법 : 응답용 객체를 따로 해서 응답 DTO를 만드는 것!(비밀번호 제외)

### Postman 테스트
- API 호출 프로그램, Postman이 없을 경우 F12를 눌러 확인 가능함
    - Authorization : No Auth

### 상태코드
- ResponseEntity.ok(body) // 200
- ResponseEntity.created(uri).body(body) // 201
- ResponseEntity.noContent().build() // 204
- ResponseEntity.badRequest().body(error) // 400
- ResponseEntity.notFound().build() // 404

### 7주차 연습문제
- 회원 검색 API
    - 검색 결과가 없는 경우에는 빈 배열 [] 이 반환되는 것을 확인함
<div align ="center">
    <img width="50%" src="./demo/projectimg/7주차_3.png">
</div>
<div align ="center">
    <img width="50%" src="./demo/projectimg/7주차_4.png">
</div>
<br>
- 오류 처리 한 곳에 모으기
    - postman이 없어서 VsCode 터미널로 확인
<div align ="center">
    <img width="50%" src="./demo/projectimg/7주차_5.png">
</div>
<br>


## 8주차는 중간고사기간입니다 ~.~ !!!!!!!!! 화이팅

## 9주차
### 오늘의 실습 순서
- 게시판 화면과 CRUD 기능을 만들어 본다
    - 단계 1 : 제공 화면 복사
    - 단계 2 : 글 엔티티 만들기 (작성자 연결)
    - 단계 3 · 4 : 글쓰기 · 목록 · 상세 보기
    - 단계 5 : 수정 · 삭제 (문제 : 남의 글도 고쳐진다!)
    - 단계 6 : 본인 확인 (서버가 글의 주인을 확인)
### 게시판
- dto > PostForm / repository > PostRepository 생성
    - PostForm : 작성자 바꿔치기를 막음
- service > PostService 생성
    - 1.검사 -> 2.작성자 찾기 -> 3.저장 순서로 글쓰기 생성
- controller > BoardController 생성
    - SecurityConfig.java 에 한 줄 추가 — 목록·상세는 누구나 가능
<div align ="center">
    <img width="50%" src="./demo/projectimg/9주차_1.png">
</div>
<br>

### 글쓰기 테스트
<div align ="center">
    <img width="50%" src="./demo/projectimg/9주차_2.png">
</div>
<br>

### 상세보기
- PostService / BoardController에 코드 작성 후 주소창/board/9999 페이지 오픈
<div align ="center">
    <img width="50%" src="./demo/projectimg/9주차_3.png">
</div>
<br>
    - 404.html으로 넘어감
<div align ="center">
    <img width="50%" src="./demo/projectimg/9주차_4.png">
</div>
<br>

### 수정 및 삭제 컨트롤러
- 남의 글이 수정되고 바뀌는 것을 방지하기 위해
    - 글쓴이 =/= 로그인한 사람이라면 403.html 실행될 수 있게 설정
    - 삭제는 본인 또는 관리자(이유:규칙 위반 글 정리)
<div align ="center">
    <img width="50%" src="./demo/projectimg/9주차_5.png">
</div>
<br>

### 9주차 연습문제
- 조회수
    - 상세 화면을 열 때마다 viewCount 1 증가
<div align ="center">
    <img width="50%" src="./demo/projectimg/9주차_6.png">
</div>
- 내가 쓴 글 모아보기
<div align ="center">
    <img width="50%" src="./demo/projectimg/9주차_7.png">
</div>

## 10주차
### 오늘의 실습 순서
– 단계 0 : 제공 화면 복사, 테스트 글 105개
– 단계 1 : 페이징 (문제 : 글이 너무 많다)
– 단계 2 : 검색 (검색 결과도 페이지로)
– 단계 3~4 : 댓글 쓰기 · 삭제
– 단계 5~6 : 삭제 정리 (문제 해결)
### 프론트 코드 확인
- 관리자 이름으로 테스트 글 105개가 생긴다
<div align ="center">
    <img width="50%" src="./demo/projectimg/10주차_1.png">
</div>
    - 한 페이지 당 몇 개를 보여줄건지? 에 대한 정렬 필요
    - PostService, BoardController 코드 변경
   <div align ="center">
    <img width="50%" src="./demo/projectimg/10주차_2.png">
</div>
<div align ="center">
    <img width="50%" src="./demo/projectimg/10주차_3.png">
</div>
 
### 검색
- 메서드 이름으로 만들면 읽기 어렵기 때문에 JPQL(쿼리를 직접 쓴다 @Query)


### 10주차 연습문제
## 11주차
### 11주차 연습문제
## 12주차
### 게시판 신청 화면
<div align ="center">
    <img width="50%" src="./demo/projectimg/12주차_1.png">
</div>

### WebSocket 켜기
- 기존 pom.xml > 의존성 아래 추가한다
- SecurityConfig.java 
    - 실시간 연결로 오른쪽 위에 연결 상태가 뜬다!
    - 연결 요청 : Network -> ws // 기대 결과 : /ws 101 Switching Protocols
    - 주고받는 글자 : /ws -> Messages // 기대 결과 : CONNECT -> CONNECTED -> SUBSCRIBE
    - 로그인 안함 : 게시판 목록 // 기대 결과 : 연결됨 (종모양은 없음)
<div align ="center">
    <img width="50%" src="./demo/projectimg/12주차_2.png">
</div>
 
 ### 남은 자리 메시지 서버
 - dto > SeatMessage.java
    - 쓰는 양 : 한 줄 record 이름(필드들)
    - 값 바꾸기 : 불가 (만들 때 정하면 끝)
    - 꺼내기 : postId()
    - 어울리는 곳 : 보내고 끝나는 메시지
<div align ="center">
    <img width="50%" src="./demo/projectimg/12주차_3.png">
</div>
 - EnrollmentService.java
    - simpMessagingTemplate : 스프링이 만들어 둔 메시지 보내는 도구
    - ConverAndSend(주소, 객체) : 객체 -> JSON -> 그 주소를 구독한 모든 브라우저
<div align ="center">
    <img width="50%" src="./demo/projectimg/12주차_4.png">
</div>

### 커밋 뒤 >> 리스너
- 리스너 : 어떤 일이 생기면 실행되도록 등록해 둔 메서드
    - SimpMessagingTemplate는 바로 브라우저에 보내지 않고 대기하다가 이벤트 발생하면 보냄.
    - 매개변수 타입이 곧 "어떤 이벤트를 기다리는가?"
<div align ="center">
    <img width="50%" src="./demo/projectimg/12주차_5.png">
</div>

### 개인 알림
- dto > Notifivation.java
<div align ="center">
    <img width="50%" src="./demo/projectimg/12주차_6.png">
</div>
    - to : admin
    - text : 홍길동님이 " ... A ... " 에 신청했습니다
    - postId : 214

- EnrollmentService.java
<div align ="center">
    <img width="50%" src="./demo/projectimg/12주차_7.png">
</div>
    - writer : 모집글 작성자의 로그인 아이디 (받는 사람)
    - username · member : confirm()에 이미 있는 값 (신청한 사람)
    - post · getAppliedCount() : 방금 +1 한 신청 인원

### 12주차 연습문제
- 1. 신청기 개선하기 // 취소 실시간
    - 11주차 연습 1. 신청 취소 -> 남은 자리가 다시 늘어난다
- 2. 댓글 알림
    - 내 글에 댓글이 달리면 oo님이 ...에 댓글을 남겼습니다
