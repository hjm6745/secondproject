# secondproject

## 프로젝트 개요
- 스프링부트 웹사이트 기능 구현 연습 (포트폴리오용)
- 기술 스택: Spring Boot 4.1.0, Java 21, Gradle, Spring Data JPA, Mustache, H2(→ PostgreSQL 예정), Lombok
- 진행 상황과 다음 할 일은 docs/PROGRESS.md 참고

## 나에 대해
- Java는 써 봤지만 Spring은 처음 배우는 중
- 교재: 『코딩 자율학습 스프링 부트 3 자바 백엔드 개발 입문』(홍팍) — 책은 Boot 3 기준, 프로젝트는 Boot 4라서 의존성 이름·설정이 다를 수 있음

## 작업 방식
- 코드를 바로 다 짜 주기보다, 순서와 이유를 먼저 설명해 줄 것 (직접 쳐 보며 배우는 중)
- 새로 나오는 Spring 개념은 한 줄로 설명해 줄 것
- Boot 3 방식과 Boot 4 방식이 다르면 알려 줄 것
- 커밋은 내가 확인한 뒤 직접 함
- 플랜 모드에서 작업할 때 ExitPlanMode(오토 모드 전환 확인)를 호출하지 말 것. 설명을 마치면 멈추고 다음 지시를 기다릴 것

## 명령어
- 빌드: ./gradlew build
- 테스트: ./gradlew test
- 실행: ./gradlew bootRun
