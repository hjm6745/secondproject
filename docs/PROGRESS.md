# 프로젝트 진행 기록

## 목표
스프링부트 웹사이트 기능 구현 (포트폴리오용)
우선 범위: REST API → PostgreSQL → JWT 로그인 → Docker 배포 → AI 서비스 연동

## 현재 상태
| 기능 | 상태 | 메모 |
|---|---|---|
| 프로젝트 세팅 | 완료 | Spring Boot 4.1.0, Java 21, JPA, Mustache, PostgreSQL, Lombok |
| REST API (CRUD) | 완료 | Article CRUD, 응답 DTO 적용, 수정·삭제 fetch 비동기 처리 |
| PostgreSQL 연동 | 진행 중 | 드라이버·접속 설정 완료(ddl-auto=update), H2 제거. 비밀번호 `${DB_PASSWORD}` 분리 완료. 초기 데이터 방식 미정 |
| 입력값 검증·예외 처리 | 완료 | Bean Validation(@Valid), @RestControllerAdvice 전역 처리, 400/404/500 구분 |
| JWT 로그인 | 진행 중 | 0~4단계 완료(Security 추가, Member 엔티티, SecurityConfig, 회원가입), 다음은 5단계 JwtProvider. HttpOnly 쿠키, 쓰기는 로그인 필요, 수정·삭제는 작성자만. 신선영 책 8~9장 참고 |
| Docker 배포 | 예정 | |
| AI 서비스 연동 | 예정 | |

## 다음 할 일
### JWT 로그인 (단계마다 실행 확인 후 커밋)
0. (완료) 사전 정리: DB 비밀번호 `${DB_PASSWORD}` 분리·변경, CommentService update·delete 메시지 "대상 댓글이 없습니다"
1. (완료) Spring Security 의존성 추가 → 모든 요청이 막히는지 확인
2. (완료) Member 엔티티·MemberRepository(email unique, password, nickname, role) → 테이블 생성 확인
3. (완료) SecurityConfig: SecurityFilterChain(Security 7 람다 DSL), STATELESS, BCrypt PasswordEncoder. 조회는 GET만 공개(`/articles/{id:\\d+}`), 회원가입·로그인·`/error` 공개, 기본은 잠금(`anyRequest().authenticated()`), CSRF 임시 비활성
4. (완료) 회원가입: SignupRequest 검증, AuthService.signup(@Transactional), 이메일 중복 409(DuplicateResourceException), signup.mustache
5. JWT: jjwt 0.12.x, `jwt.secret=${JWT_SECRET}`, JwtProvider(생성·검증)
6. 로그인/로그아웃: 비밀번호 확인 후 HttpOnly 쿠키(SameSite=Lax) 발급, 로그아웃은 Max-Age=0, login.mustache
7. JwtAuthenticationFilter(OncePerRequestFilter): 쿠키 토큰 검증 → SecurityContext 저장
8. 401/403을 ErrorResponse 형식 JSON으로(EntryPoint, AccessDeniedHandler), CSRF 다시 켜기(쿠키 기반 CSRF 토큰 설정)
9. Article·Comment에 작성자(@ManyToOne Member) 연결, 작성자만 수정·삭제(403), 본인 글만 버튼 노출

### 이후
- PostgreSQL 초기 데이터 넣는 방법 정하기 (data.sql 비활성 상태)
- 테스트 코드 정리 (null 기대 테스트가 예외 방식과 맞지 않아 build 실패 가능)
- `/hi`, `/bye`, `/hello.html` 공개 여부 결정 (현재 로그인 필요 상태)
- 리프레시 토큰
- Docker로 배포 (PostgreSQL 컨테이너 포함)
- AI 서비스 연동

## 결정 사항
- 2026-11-26 구현 순서: PostgreSQL 교체 → JWT 로그인 → Docker 배포 — 홍팍 책 프로젝트를 기반으로 확장하기 위해
- 2026-11-28 `ddl-auto=update` 사용 — 앱을 재시작해도 PostgreSQL 데이터가 지워지지 않도록
- 2026-11-28 `spring.sql.init.mode=never` — 외부 DB에서 data.sql이 실행될 때마다 데이터가 중복으로 들어가는 것을 막기 위해
- 2026-11-28 ID 등 객체 비교는 `!=` 대신 `.equals()` 사용 — Long 같은 래퍼 타입은 `!=`가 값이 아니라 참조를 비교하기 때문
- 2026-11-30 검증은 DTO의 Bean Validation 어노테이션 + 컨트롤러 `@Valid` — 규칙을 데이터 옆에 두고, 컨트롤러 진입 전에 잘못된 입력을 걸러내기 위해
- 2026-11-30 에러 응답은 `@RestControllerAdvice(basePackages = api)` 한 곳에서 `ErrorResponse(status, message, errors)` 형식으로 — 응답 모양 통일. Mustache 화면 컨트롤러는 제외하고 try-catch로 리다이렉트 처리
- 2026-11-30 "대상 없음"은 직접 만든 `ResourceNotFoundException`(404), 잘못된 요청은 `IllegalArgumentException`(400) — 서비스가 null을 반환하면 원인을 구분할 수 없기 때문
- 2026-11-30 테스트 코드는 H2 제거 이후 사용하지 않음
- 2026-12-03 JWT는 HttpOnly 쿠키에 보관 — JS가 토큰을 읽지 못하게 해 XSS로 탈취되는 것을 막기 위해. 대신 쿠키가 자동 전송되므로 CSRF 대비 필요
- 2026-12-03 권한 범위: 조회는 공개, 작성은 로그인, 수정·삭제는 작성자 본인만 — 일반 게시판 구조
- 2026-12-03 회원 엔티티 이름은 Member — `user`는 PostgreSQL 예약어라 테이블명 충돌
- 2026-12-03 Spring Security 7(Boot 4)은 람다 DSL만 지원, jjwt는 0.12.x 사용 — 책(Boot 3) 예제와 설정·API가 다름
- 2026-12-03 Security 규칙은 "기본 잠금, 필요한 것만 공개" — 새 화면을 추가해도 실수로 공개되지 않도록
- 2026-12-03 `/articles/{id:\\d+}` 숫자 제한 — `{id}`가 `/articles/new`까지 잡아 글쓰기 화면이 공개되는 것을 막기 위해
- 2026-12-03 CSRF는 4단계 POST를 위해 임시 비활성, 8단계에서 쿠키 방식에 맞게 재활성
- 2026-12-03 Member는 UserDetails를 구현하지 않음 — 로그인 API에서 passwordEncoder.matches로 직접 비교하고 이후는 JWT로 판단
- 2026-12-04 요청·응답 DTO는 record로 분리, 응답에 password 제외 — 엔티티를 그대로 반환하면 비밀번호 해시가 노출되기 때문
- 2026-12-04 새 코드는 생성자 주입(@RequiredArgsConstructor + final) — 주입 누락을 컴파일 시점에 잡기 위해

## 작업 기록
### 2026-12-04
- 4단계: DuplicateResourceException(409) 핸들러, SignupRequest/SignupResponse(record), AuthService.signup, POST /api/auth/signup(201), signup.mustache
### 2026-12-03
- 예외 처리 흐름·@Transactional 정리, JWT 로그인 구현 계획 수립
- 0단계: DB 비밀번호 환경 변수 분리, 댓글 예외 메시지 수정
- 1단계: spring-boot-starter-security 추가, 기본 동작(로그인 화면·401·CSRF 403) 관찰
- 2단계: Role enum, Member 엔티티(정적 팩토리), MemberRepository(findByEmail, existsByEmail)
- 3단계: SecurityConfig(STATELESS, formLogin·httpBasic 비활성, 조회 공개 규칙, BCrypt PasswordEncoder)
- 참고: 터미널 bootRun은 compileJava 실패(JDK 21 경로 의심) → IntelliJ 실행 + Talend로 확인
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
