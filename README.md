# 냠냠코치 백엔드

자바 전공 Web(Backend) PJT 5팀 결과물입니다.  
초기 구현은 `Servlet + JSP + MVC` 구조로 개발하였으며, 이후 `Spring Boot 3.5.0` 기반으로 마이그레이션하였습니다.  
PDF 명세서 `자바전공_냠냠코치_15_05_백앤드.pdf` 기준으로 현재 구현 범위를 정리했습니다.

## Spring Boot 마이그레이션 요약

기존 Servlet/JSP 프로젝트를 Spring Boot 3.5.0 (Jakarta EE) 기반으로 전환한 작업 내역입니다.

### 1. 의존성 변경 (pom.xml)

| 항목 | 변경 전 | 변경 후 |
| --- | --- | --- |
| 프레임워크 | 없음 (Pure Servlet) | `spring-boot-starter-parent 3.5.0` |
| JSP 엔진 | Tomcat 내장 | `tomcat-embed-jasper` (provided) |
| JSTL | `jakarta.servlet.jsp.jstl` | `jakarta.tags` (glassfish 구현체 포함) |
| DB 연결 | `db.properties` + `DBUtil` | `application.properties` (DataSource 설정) |

### 2. 설정 파일

- `db.properties` → `src/main/resources/application.properties` 로 통합
- JSP 뷰 리졸버 설정 추가: `spring.mvc.view.prefix=/WEB-INF/views/`, `spring.mvc.view.suffix=.jsp`
- JSP 파일 전체를 `src/main/webapp/WEB-INF/views/` 하위로 이동 (직접 URL 접근 차단)

### 3. 계층별 변경 사항

**DAO 계층**
- 싱글톤 패턴 제거 (`getInstance()`, `private` 생성자, `static` 인스턴스)
- `@Repository` 어노테이션 추가 → Spring이 빈으로 관리
- 내부 JDBC 구현은 `DBUtil` 기반 유지 (JdbcTemplate 전환 보류)

**Service 계층**
- 싱글톤 패턴 제거
- `@Service` 어노테이션 추가
- DAO를 `private final` 필드로 선언하고 생성자 주입으로 의존성 수신

**Controller 계층**
- `HttpServlet` 상속 제거, `@Controller` + `@RequestMapping` 으로 전환
- `doGet` / `doPost` / `process()` 제거 → 각 기능별 메서드로 분리
- `HttpServletRequest` / `HttpServletResponse` 대신 `@RequestParam`, `Model`, `HttpSession` 직접 주입
- `request.setAttribute()` → `model.addAttribute()`
- `request.getRequestDispatcher().forward()` → 뷰 이름 문자열 반환 (`"diet/dietMain"`)
- `response.sendRedirect()` → `"redirect:/diet/list"` 형식 반환

**DataInitializer**
- `ServletContextListener` → `ApplicationRunner` 구현체로 전환
- `@Component` 추가, `contextInitialized()` → `run()` 메서드로 변경

### 4. JSP URL 경로 수정

JSP 파일이 `/WEB-INF/views/` 하위로 이동하면서 상대경로가 깨지는 문제 발생.  
모든 `href`, `action` 속성을 절대경로로 통일:

```
// 변경 전 (상대경로 — 현재 URL 기준으로 해석되어 /diet/diet/xxx 등 오작동)
href="diet/searchFood"
action="diet/saveDiet"

// 변경 후 (절대경로)
href="${pageContext.request.contextPath}/diet/searchFood"
action="${pageContext.request.contextPath}/diet/saveDiet"
```

대상 파일: `index.jsp`, `header.jspf`, `dietMain.jsp`, `dietList.jsp`, `dietDetail.jsp`, `dietEdit.jsp`, `searchFood.jsp`, `analyze.jsp`, `memberProfile.jsp`

### 5. 로그인 인터셉터 추가

기존 서블릿의 각 메서드별 세션 체크 로직을 Spring `HandlerInterceptor`로 통합.

- `domain/interceptor/LoginInterceptor.java`: 세션에 `loginId`가 없으면 로그인 페이지로 redirect
- `common/config/WebConfig.java`: `/diet/**` 경로에 인터셉터 적용, `/diet/home` 제외

### 6. 역할 분담

| 담당 | 작업 영역 |
| --- | --- |
| 팀원 | Member/User 도메인 (MemberController, MemberService, MemberDao) |
| 본인 | Diet 도메인 (DietController, DietService, DietDao, FoodService, FoodDao), 공통 인프라 (pom.xml, application.properties, 인터셉터) |

## 프로젝트 개요

- 프로젝트명: 냠냠코치
- 목적: 음식 데이터를 검색하고, 사용자의 식단을 기록/관리하며, 당일 영양 섭취를 분석하는 웹 서비스
- 구조: `Controller -> Service -> DAO -> DTO`
- 실행 방식: JSP 기반 서버 렌더링

![메인화면](./img/image.png)

## 기술 스택

- Java 21
- Jakarta Servlet 6.0
- JSP / JSTL
- Maven
- Apache Tomcat
- MySQL 8.x + JDBC
- HTML / CSS / JavaScript

## 주요 구현 기능

### 1. 회원 기능

- 회원가입
- 로그인 / 로그아웃
- 회원정보 조회
- 회원정보 수정
- 회원 탈퇴(비활성화)
- 관리자 계정의 전체 회원 목록 조회

![alt text](./img/image-1.png)

![alt text](./img/image-2.png)

![alt text](./img/image-3.png)

### 2. 식단 기능

- 음식 DB MySQL 연동 (19,495건)
- 음식명 기반 음식 검색
- 검색 결과를 장바구니처럼 담아 식단 저장
- 내 식단 목록 조회
- 식단 상세 조회
- 식단 수정
- 식단 삭제

![alt text](./img/image-4.png)

![alt text](./img/image-6.png)

![alt text](./img/image-5.png)


### 3. 영양 분석 기능

- 오늘 날짜 기준 식단만 필터링
- 총 칼로리, 탄수화물, 단백질, 지방 합산
- Atwater 공식 기반 에너지 계산
- 권장 섭취량 대비 비율 계산
- 탄/단/지 비율 분석 결과 출력

![alt text](./img/image-7.png)

## PDF 명세 대비 구현 현황

### 구현 완료

| 기능 번호 | 명세 기준 기능 | 현재 구현 상태 |
| --- | --- | --- |
| F101 | 음식 검색 및 식단 등록 | 완료 |
| F102 | 식단 상세 조회 | 완료 |
| F103 | 식단 수정 | 완료 |
| F104 | 식단 삭제 | 완료 |
| F105 | 식단 영양 분석 | 완료 |
| F106 | 회원가입 | 완료 |
| F107 | 회원 조회 | 완료 |
| F108 | 회원정보 수정 | 완료 |
| F109 | 회원 탈퇴 | 완료 |
| F110 | 로그인 / 로그아웃 | 완료 |

### 미구현 또는 확장 필요

| 기능 번호 | 명세 기준 기능 | 현재 상태 |
| --- | --- | --- |
| F111 | 조건 기반 검색 / 정렬 확장 | 미구현 |
| F112 | 추가 회원/식단 조회 확장 기능 | 미구현 |
| F113 | 추가 회원 인증/관리 확장 기능 | 미구현 |
| F114 | 식단 CRD 확장 기능 | 일부 미구현 |
| F115 | 통계/분석 확장 기능 | 일부 미구현 |
| F116 | AI 기반 추천 기능 | 미구현 |
| F117 | AI 기반 분석 기능 | 미구현 |

## DB 설계

![ERD](./img/ERD.png)

### 테이블 구성

| 테이블 | 설명 |
| --- | --- |
| `member` | 회원 정보 (loginId, 비밀번호 해시/솔트, 이름, 키, 몸무게, 질병, 상태) |
| `food_nutrition` | 음식 영양정보 19,495건 (식품코드, 식품명, 카테고리, 칼로리, 단백질, 지방, 탄수화물 등) |
| `diet_logs` | 식단 기록 헤더 (사용자 ID, 기록 일시) |
| `diet_log_items` | 식단별 음식 항목 (식단 ID, 식품코드, 섭취량) |

### 변경 내역 (인메모리 → MySQL)

- **회원 데이터**: 메모리 컬렉션 → `member` 테이블
- **식단 데이터**: 메모리 컬렉션 → `diet_logs` + `diet_log_items` 테이블
- **음식 데이터**: CSV 파일 메모리 적재 → `food_nutrition` 테이블
- 서버 시작 시 `DataInitializer`가 테이블 자동 생성 및 더미 회원 데이터 삽입
- 음식 데이터(19,495건)는 별도 dump 파일로 제공 (용량 문제로 저장소 미포함)

## 실제 구현 기준 보완 설명

- 모든 데이터는 MySQL DB에 영구 저장되며 서버 재시작 시 유지됩니다.
- DB 접속 정보는 `src/main/resources/db.properties`에서 관리합니다.
- 관리자 계정은 애플리케이션 시작 시 기본값으로 생성됩니다.
- 비밀번호는 salt + hash 방식으로 저장하도록 구현되어 있습니다.
- 영양 분석은 당일 식단 기준으로 계산됩니다.

## 프로젝트 구조

```text
src/main/java/com/ssafy/yumyumcoach
├─ domain
│  ├─ common
│  │  ├─ DataInitializer.java     ← 서버 시작 시 테이블 자동 생성
│  │  └─ util
│  │     ├─ DBUtil.java           ← JDBC 연결 유틸
│  │     └─ PasswordHasher.java
│  ├─ diet
│  │  ├─ controller / DietServlet.java
│  │  ├─ dao       / DietDao, DietDaoImpl, FoodDao, FoodDaoImpl
│  │  ├─ dto       / DietDto, DietItemDto, FoodDto
│  │  └─ service   / DietService, DietServiceImpl, FoodService, FoodServiceImpl
│  └─ user
│     ├─ MemberServlet.java
│     ├─ MemberDao, MemberDaoImpl
│     ├─ MemberDto
│     ├─ MemberService, MemberServiceImpl
│     └─ ...

src/main/resources
├─ db.properties                  ← DB 접속 정보 (로컬 환경에 맞게 수정)
└─ schema.sql                     ← 참고용 DDL 스크립트

src/main/webapp
├─ diet
├─ member
├─ assets
└─ WEB-INF
```

## 실행 방법

1. MySQL에서 `yumyumcoach` DB를 생성합니다. (서버 시작 시 자동 생성됨)
2. `src/main/resources/db.properties`에서 DB 접속 정보를 확인합니다.
3. 음식 데이터 dump 파일을 아래 명령어로 적재합니다.
   ```bash
   mysql -u ssafy -p yumyumcoach < SSAFY_COACH_Dump.sql
   ```
4. Maven 프로젝트로 import 합니다.
5. Tomcat 서버에 배포 후 실행합니다.

예상 환경

- JDK 21
- Maven
- Tomcat 10 이상
- MySQL 8.x

## 한계 및 개선 포인트

- AI 기능(F116, F117)은 아직 연결되지 않았습니다.
- 검색/통계/조건 필터링 등 추가 요구사항은 확장 여지가 있습니다.
- 음식 데이터(19,495건) dump 파일은 용량 문제(300MB)로 저장소에 포함되지 않습니다.

## 참고

- 요구사항 기준 문서: `c:/Users/SSAFY/Downloads/자바전공_냠냠코치_15_05_백앤드.pdf`
