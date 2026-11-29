# DEVELOPMENT_LOG

## 2026-11-27 (M0) 프로젝트 세팅
- 한 것: Spring Boot 4.2 프로젝트 생성, Docker Compose로 MySQL 8.4(3307) 구성, Spring-DB 연결 확인
- 배운 것: (예: 컨테이너/볼륨 개념, 포트 매핑 3307:3306 방향, compose의 환경변수는 최초 생성 시에만 적용)
- 막혔던 것 / 해결: (예: YAML 목록 문법 `- `, Database 탭 호스트 칸에 포트까지 넣어서 접속 실패 → 호스트/포트 분리)

## 2026-11-29 (M1) Category CRUD - 진행 중
- 한 것
  - `category` 패키지 생성 (기능별 패키지 구조)
  - `Category` 엔티티: `id`(Long, PK, AUTO_INCREMENT), `name`(String, NOT NULL, 최대 25자)
  - `CategoryRepository`: `JpaRepository<Category, Long>` 상속
  - `CategoryService`: `create(String name)`, `findAll()`
  - 설계 결정: `member_id`는 Member가 생기는 M6 이후(M7)에 추가하기로 함
- 확인한 것
  - 앱 실행 시 `create table category (...)` 로그 확인, 재실행 시에는 다시 생성되지 않음
  - `Found 1 JPA repository interface` 로그 확인, Service 추가 후에도 앱 정상 실행
  - Database 창에서 `category` 테이블(id, name) 확인
  - 임시 `Playground`로 `new Category("영화")` 실행: `getName()`은 영화, `getId()`는 null (실험 후 삭제)
- 배운 것
  - 엔티티: 클래스 = 테이블, 필드 = 컬럼, 객체 하나 = 행 하나
  - `@Id` + `@GeneratedValue(IDENTITY)`: PK 번호는 DB가 매김. 그래서 생성자에서 id를 받지 않고, `new` 직후에는 id가 null
  - 기본 생성자는 JPA가 쓰는 것이라 `protected`로 둠
  - `ddl-auto: update`: 엔티티와 DB를 비교해서 차이만 반영. 추가는 해주지만 컬럼 삭제나 이름 변경은 반영하지 않음
  - `JpaRepository`를 상속하면 `save`, `findById`, `findAll`, `delete`를 바로 쓸 수 있음
  - 파생 쿼리 메서드: `findByName`처럼 메서드 이름으로 쿼리가 만들어짐
  - Service는 `@Service`로 스프링이 관리하고, 리포지토리는 생성자로 주입받음
  - `private final`: private은 클래스 밖에서 접근 불가, final은 한 번 넣은 값을 바꿀 수 없음
  - `@Transactional`: 전부 성공하거나 전부 취소되는 작업 묶음. 조회는 `readOnly = true`
  - 자바 기본: 클래스 이름은 대문자, 변수·메서드 이름은 소문자로 시작 / 메서드 선언에는 반환 타입이 필요 / `A.b(c)`는 "A에게 b를 시킨다" / `Category`는 한 개, `List<Category>`는 목록
- 막혔던 것 / 해결
  - 필드 이름을 `Id`로 작성 → `id`로 변경 (⇧F6)
  - 클래스 이름을 `categoryService`로 작성 → `CategoryService`로 변경
  - `private final` 필드에 빨간 줄 → 생성자에서 값을 넣지 않아서. 생성자 추가로 해결
  - `category.save(name)` 에러 → 저장은 리포지토리의 일. `categoryRepository.save(category)`로 수정
  - `public findAll()` 에러 → 반환 타입 누락. `List<Category>` 추가
  - Database 창에 테이블이 안 보임 → 스키마 미선택. `engcard` 스키마 체크
  - `category.name`에서 `name has private access` 에러 → `getName()`으로 접근
- 아직 헷갈리는 것
  - 생성자와 `this.name = name`
  - 메서드의 반환 타입
  - 생성자 주입이 왜 동작하는지
  - `@Transactional`이 필요한 이유
- 다음 할 일: Playground로 자바 기본 연습 → Controller(POST/GET) → 수정·삭제