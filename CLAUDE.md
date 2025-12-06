# CLAUDE.md

이 파일은 Claude Code(claude.ai/code)가 이 저장소의 코드로 작업할 때 지침을 제공합니다.

**중요**: 이 프로젝트에서는 모든 응답을 한국어로 작성해야 합니다.

## 프로젝트 개요

JPA, QueryDSL, Thymeleaf를 사용하는 Spring Boot 2.7.8 게시판 애플리케이션. 패키지명: `org.zerock.board`

## 빌드 및 실행 명령어

```bash
# 프로젝트 빌드
./gradlew build

# 애플리케이션 실행 (포트 8009)
./gradlew bootRun

# 테스트 실행
./gradlew test

# 빌드 산출물 삭제
./gradlew clean

# QueryDSL Q-클래스 생성 (컴파일 시 자동 생성됨)
./gradlew compileJava
```

## 데이터베이스 설정

- **데이터베이스**: MariaDB (localhost:3306/springex)
- **인증정보**: springuser / 54321
- **자동 스키마**: DDL auto-update 활성화
- 애플리케이션 시작 전 데이터베이스가 실행 중이어야 함

## 아키텍처

### 엔티티 관계

- **Board** (tbl_board)는 **Member** (tbl_member)와 ManyToOne 관계
- Board.writer가 Member.email을 참조 (FK → PK 패턴)
- Board.writer는 LAZY 로딩 전략 사용 (N+1 쿼리 방지)
- 두 엔티티 모두 **BaseEntity**를 상속하여 regDate/modDate 자동 추적

**중요**: BaseEntity의 날짜 필드가 자동으로 채워지려면 메인 애플리케이션 클래스에 `@EnableJpaAuditing`이 필요합니다. 없는 경우 `Chap13Ex3Application.java`에 추가:
```java
@EnableJpaAuditing
@SpringBootApplication
public class Chap13Ex3Application { ... }
```

### 서비스 레이어 패턴

서비스 인터페이스(예: `BoardService`)는 DTO/Entity 변환을 위한 default 메서드 포함:
- `dtoToEntity()`: DTO를 Entity로 변환
- `entityToDTO()`: Entity를 집계된 데이터와 함께 DTO로 변환

구현 클래스(예: `BoardServiceImpl`)는 Repository를 주입받아 비즈니스 로직 구현.

### Repository 패턴

Repository는 두 가지를 상속:
1. `JpaRepository<Entity, ID>` - 기본 CRUD 작업
2. `QuerydslPredicateExecutor<Entity>` - QueryDSL을 통한 동적 쿼리 지원

커스텀 쿼리는 JPQL과 함께 `@Query` 사용 (예: `BoardRepository.getBoardWithWriter` 참조).

### QueryDSL 설정

- Q-클래스는 `build/generated/querydsl/`에 생성됨
- annotationProcessor 방식 사용 (com.ewerk 플러그인 사용 안 함)
- Q-클래스는 컴파일 시 자동으로 재생성됨
- annotationProcessor 의존성에 `jakarta.persistence`와 `jakarta.annotation` 포함 필요

### 컨트롤러 구조

컨트롤러는 다음을 사용:
- `@RequiredArgsConstructor` - 의존성 주입
- RedirectAttributes - POST 작업 후 플래시 메시지 전달
- Thymeleaf 템플릿은 `src/main/resources/templates/`에 위치

## 주요 파일

- **application.properties**: 데이터베이스 설정, JPA 설정, 서버 포트
- **build.gradle**: QueryDSL 설정 (49-83라인), 의존성 관리
- **entity 패키지**: JPA 어노테이션이 적용된 도메인 모델
- **repository 패키지**: QueryDSL 지원이 포함된 데이터 접근 인터페이스
- **service 패키지**: DTO/Entity 변환 default 메서드를 포함한 비즈니스 로직
