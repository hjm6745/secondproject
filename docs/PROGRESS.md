# 프로젝트 진행 기록

## 목표
스프링부트 웹사이트 기능 구현 (포트폴리오용)
우선 범위: REST API → PostgreSQL → JWT 로그인 → Docker 배포 → AI 서비스 연동

## 현재 상태
| 기능 | 상태 | 메모 |
|---|---|---|
| 프로젝트 세팅 | 완료 | Spring Boot 4.1.0, Java 21, JPA, Mustache, H2, Lombok |
| REST API (CRUD) | 완료 | Article CRUD, 응답 DTO 적용, 수정·삭제 fetch 비동기 처리, 테스트 코드 수정 |
| PostgreSQL 연동 | 진행 중 | 드라이버·접속 설정 완료(ddl-auto=update). H2 의존성은 아직 남아 있음, 실제 접속 확인 필요 |
| JWT 로그인 | 예정 | 신선영 책 8~9장 참고 |
| Docker 배포 | 예정 | |
| AI 서비스 연동 | 예정 | |

## 다음 할 일
1. PostgreSQL 연동 마무리: bootRun으로 접속·CRUD 확인, 초기 데이터 넣는 방법 정하기(data.sql 비활성 상태), 테스트가 어떤 DB로 도는지 정리, H2 의존성 정리
2. Spring Security + JWT 로그인 추가
3. Docker로 배포 (PostgreSQL 컨테이너 포함)
4. AI 서비스 연동

## 결정 사항
- 2026-11-26 구현 순서: PostgreSQL 교체 → JWT 로그인 → Docker 배포 — 홍팍 책 프로젝트를 기반으로 확장하기 위해
- 2026-11-28 `ddl-auto=update` 사용 — 앱을 재시작해도 PostgreSQL 데이터가 지워지지 않도록
- 2026-11-28 `spring.sql.init.mode=never` — 외부 DB에서 data.sql이 실행될 때마다 데이터가 중복으로 들어가는 것을 막기 위해
- 2026-11-28 ID 등 객체 비교는 `!=` 대신 `.equals()` 사용 — Long 같은 래퍼 타입은 `!=`가 값이 아니라 참조를 비교하기 때문

## 작업 기록
### 2026-11-28
- PostgreSQL 드라이버 추가, application.properties에 접속 설정 (H2 URL은 주석 처리)
- ID 비교 `!=` → `.equals()` 변경, Claude 관련 md·SKILL 파일 정리
### 2026-11-25
- Article 응답을 DTO로 변경, 수정·삭제를 fetch로 전환
- 테스트 코드 수정 완료
### 2026-11-23
- fetch 메서드 추가, 비동기 처리 방식으로 수정
