# OX 퀴즈 프로젝트 실행

## 1. MySQL 데이터베이스 만들기
MySQL 명령창에서 아래 SQL을 실행합니다.

```sql
CREATE DATABASE oxquiz DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 2. DB 비밀번호 설정
`src/main/resources/application.properties`의 `spring.datasource.password` 기본값을 본인 MySQL 비밀번호로 바꾸거나, 실행 환경변수 `DB_PASSWORD`를 설정합니다.

## 3. IntelliJ 실행
프로젝트 폴더 `oxquiz`를 열고 Gradle 동기화가 끝날 때까지 기다립니다. JDK 17을 사용합니다.

## 4. 관리자 계정 생성
테스트 폴더의 `AdminInsertTest`를 한 번 실행합니다. 기본 관리자 계정은 `root` / `admin`입니다. 이미 root가 있으면 중복 생성하지 않습니다. 실제 배포 전에는 반드시 비밀번호를 변경하세요.

## 5. 실행
`OxquizApplication` 실행 후 http://localhost:8080 접속.

- 회원가입: 가입 후 관리자가 승인해야 퀴즈 이용 가능
- 관리자 로그인: root / admin
- 관리자 문제 관리: `/admin/quiz`
- 회원 승인: `/admin/members`

Spring Boot 4.2.0, Java 17 기준으로 구성했습니다. 처음 실행할 때 Gradle이 Maven Central에서 의존성을 내려받아야 합니다.
