# 프로젝트 진행 기록

## 목표
스프링부트 웹사이트 기능 구현 (포트폴리오용)
우선 범위: REST API → PostgreSQL → JWT 로그인 → Docker 배포 → AI 서비스 연동

## 현재 상태
| 기능 | 상태 | 메모 |
|---|---|---|
| 프로젝트 세팅 | 완료 | Spring Boot 4.1.0, Java 21, JPA, Mustache, PostgreSQL, Lombok |
| REST API (CRUD) | 완료 | Article CRUD, 응답 DTO 적용, 수정·삭제 fetch 비동기 처리 |
| PostgreSQL 연동 | 진행 중 | 드라이버·접속 설정 완료(ddl-auto=update), H2 제거. 초기 데이터 방식 미정, 비밀번호 환경 변수 처리 필요 |
| 입력값 검증·예외 처리 | 완료 | Bean Validation(@Valid), @RestControllerAdvice 전역 처리, 400/404/500 구분 |
| JWT 로그인 | 예정 | 신선영 책 8~9장 참고 |
| Docker 배포 | 예정 | |
| AI 서비스 연동 | 예정 | |

## 다음 할 일
1. DB 비밀번호를 `${DB_PASSWORD}` 환경 변수로 분리하고 비밀번호 변경 (현재 파일에 값이 남아 있고 커밋에 포함됨)
2. 댓글 수정·삭제 예외 메시지 수정: "대상 게시글이 없습니다" → "대상 댓글이 없습니다" (CommentService)
3. PostgreSQL 연동 마무리: 초기 데이터 넣는 방법 정하기 (data.sql 비활성 상태)
4. Spring Security + JWT 로그인 추가
5. Docker로 배포 (PostgreSQL 컨테이너 포함)
6. AI 서비스 연동

## 결정 사항
- 2026-11-26 구현 순서: PostgreSQL 교체 → JWT 로그인 → Docker 배포 — 홍팍 책 프로젝트를 기반으로 확장하기 위해
- 2026-11-28 `ddl-auto=update` 사용 — 앱을 재시작해도 PostgreSQL 데이터가 지워지지 않도록
- 2026-11-28 `spring.sql.init.mode=never` — 외부 DB에서 data.sql이 실행될 때마다 데이터가 중복으로 들어가는 것을 막기 위해
- 2026-11-28 ID 등 객체 비교는 `!=` 대신 `.equals()` 사용 — Long 같은 래퍼 타입은 `!=`가 값이 아니라 참조를 비교하기 때문
- 2026-11-30 검증은 DTO의 Bean Validation 어노테이션 + 컨트롤러 `@Valid` — 규칙을 데이터 옆에 두고, 컨트롤러 진입 전에 잘못된 입력을 걸러내기 위해
- 2026-11-30 에러 응답은 `@RestControllerAdvice(basePackages = api)` 한 곳에서 `ErrorResponse(status, message, errors)` 형식으로 — 응답 모양 통일. Mustache 화면 컨트롤러는 제외하고 try-catch로 리다이렉트 처리
- 2026-11-30 "대상 없음"은 직접 만든 `ResourceNotFoundException`(404), 잘못된 요청은 `IllegalArgumentException`(400) — 서비스가 null을 반환하면 원인을 구분할 수 없기 때문
- 2026-11-30 테스트 코드는 H2 제거 이후 사용하지 않음

## 작업 기록
### 2026-11-30
- 입력값 검증 추가: validation 의존성, DTO 검증 규칙·메시지, 컨트롤러 `@Valid`
- 전역 예외 처리: exception 패키지(ErrorResponse, ResourceNotFoundException, GlobalExceptionHandler)
- Article·CommentService의 null 반환을 예외로 교체, 화면 컨트롤러는 try-catch로 리다이렉트 유지
### 2026-11-28
- PostgreSQL 드라이버 추가, application.properties에 접속 설정 (H2 URL은 주석 처리)
- ID 비교 `!=` → `.equals()` 변경, Claude 관련 md·SKILL 파일 정리
### 2026-11-25
- Article 응답을 DTO로 변경, 수정·삭제를 fetch로 전환
- 테스트 코드 수정 완료
### 2026-11-23
- fetch 메서드 추가, 비동기 처리 방식으로 수정
