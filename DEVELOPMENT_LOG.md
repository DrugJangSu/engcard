# DEVELOPMENT_LOG
 
## 2026-11-27 (M0) 프로젝트 세팅
- 한 것
  - Spring Boot 4.2 프로젝트 생성
  - Docker Compose로 MySQL 8.4(호스트 포트 3307) 구성
  - Spring-DB 연결 확인
- 배운 것
  - 컨테이너와 볼륨 개념
  - 포트 매핑 `3307:3306`의 방향
  - compose의 환경변수는 최초 생성 시에만 적용됨
- 막혔던 것 / 해결
  - YAML 목록 문법(`- `)
  - Database 탭 호스트 칸에 포트까지 넣어서 접속 실패 → 호스트와 포트를 분리해서 입력
## 2026-11-29 (M1) Category CRUD - Entity·Repository·Service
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
## 2026-11-30 ~ 12-02 (M1) Category CRUD - Controller(GET/POST)
- 한 것
  - 계획 변경: Playground 연습은 건너뛰고 Controller를 만들면서 익히기로 함
  - `CategoryController`: `@RestController`, `@RequestMapping("/api/categories")`, `CategoryService` 생성자 주입
  - 목록 조회 `GET /api/categories` → `findAll()`
  - 생성 `POST /api/categories` → `create()`, 요청은 `CategoryCreateRequest`(record)로 받음
  - `category.http` 작성 (IntelliJ HTTP Client로 요청 테스트), 여기까지 커밋
  - 수정 기능 시작: `Category.changeName()`, `CategoryService.update(id, name)`
- 확인한 것
  - 브라우저에서 `GET /api/categories` → `[]` (Firefox JSON 보기에서는 빈 화면, 원시 데이터 탭에서 확인)
  - `POST` → 200, `{"name": "영화", "id": 1}` / 이어서 `GET` → 목록에 1번 포함
- 배운 것
  - 요청 흐름: Controller → Service → Repository → DB. Controller는 Service에게만 일을 시킴
  - `@RestController`: 반환값을 JSON으로 응답 / `@RequestMapping`: 클래스가 담당하는 기본 주소
  - `@GetMapping`, `@PostMapping`: 요청 방식별로 메서드를 연결
  - `@RequestBody`: 요청 JSON을 객체(record)로 받음. `request.name()`으로 값을 꺼냄
  - `record`: 데이터만 담는 간단한 클래스. 괄호 안 항목마다 꺼내는 메서드(`name()`)가 자동으로 생김
  - 메서드 선언 읽는 법: `public Category create(String name)` → 앞의 `Category`는 돌려주는 것, 괄호 안은 넣어줘야 하는 것
  - Controller의 생성자 주입은 Service가 Repository를 받는 것과 같은 모양 (필드 + 생성자 + `this.x = x`)
  - `@Transactional` 안에서 엔티티 값을 바꾸면 `save` 없이도 DB에 반영됨
  - 405 Method Not Allowed: 주소는 맞지만 그 요청 방식을 받는 메서드가 없다는 뜻
- 막혔던 것 / 해결
  - Controller에서 `categoryRepository.findAll()` 호출 → Controller가 가진 필드는 `categoryService`뿐. `categoryService.findAll()`로 수정
  - POST 메서드 반환 타입을 `List<Category>`로 작성 → 하나를 만들어 돌려주므로 `Category`
  - `return create();` → 앞에 대상이 없으면 자기 자신의 메서드를 부름. `categoryService.create(request.name())`으로 수정
  - POST 요청에 405 → 코드 수정 후 앱을 재실행하지 않아서 발생. 재실행으로 해결
  - `category = Category.changeName(name);` → 대문자 `Category`는 클래스, 소문자 `category`가 찾아온 객체. `changeName`은 `void`라 대입도 불필요. `category.changeName(name);`으로 수정
## 2026-12-03 (M1) Category CRUD - 수정·삭제, 완료
- 한 것
  - 수정 `PUT /api/categories/{id}` → `update()`, 요청은 `CategoryUpdateRequest`(record)
  - 삭제 `DELETE /api/categories/{id}` → `delete()` (Service에서 `findById`로 찾은 뒤 `categoryRepository.delete`)
  - 안내용 주석 정리, M1 마무리 커밋
- 확인한 것
  - `PUT /api/categories/1` → 200, 이름이 "영화 리뷰"로 변경
  - `DELETE /api/categories/1` → 200(본문 없음), 이어서 `GET` → `[]`
- 배운 것
  - 대상을 지정하는 요청(수정·삭제)은 주소에 `/{id}`를 붙이고 `@PathVariable`로 받음. 목록·생성은 대상이 없어서 기본 주소 그대로
  - 메서드 괄호 안은 `타입 이름` 순서. 받은 것은 메서드 안에서 그 이름으로 사용
  - `request`는 요청 전체, `request.name()`은 그 안의 이름(String). 받는 쪽이 원하는 타입에 맞춰 넘겨야 함
  - `void`는 돌려주는 것이 없다는 약속이라 `return 값`을 쓰지 않음. 수정은 바뀐 결과를 돌려주고, 삭제는 돌려줄 것이 없음
  - `findById(id).orElseThrow(...)`: 없는 번호면 예외 발생
- 막혔던 것 / 해결
  - `@PutMapping`에 `("/{id}")` 누락 → 추가
  - `categoryService.update(id, request)` → `request.name()`으로 이름을 꺼내서 전달
  - `void` 메서드에 `return categoryService.delete(id);` → `return` 삭제
- 아직 헷갈리는 것
  - `request`, `id` 같은 이름이 어디서 오는지
  - 메서드를 부를 때 괄호 안에 무엇을 넣어야 하는지
- 개선할 점 (M4에서)
  - 없는 id를 수정·삭제하면 500 → 404로 응답하도록 변경
  - 생성은 201, 삭제는 204로 응답
- 다음 할 일: M2 Card CRUD

## 2026-12-03 ~ 12-05 (M2) Card CRUD - Entity부터 Controller(GET/POST)까지
- 한 것
  - `card` 패키지 생성
  - `Card` 엔티티: `id`, `category`(`@ManyToOne`, `category_id`), `expression`(NOT NULL, 200자), `meaning`(NOT NULL, 500자), `example`(500자), `memo`(500자), `createdAt`(NOT NULL)
  - 설계 결정: `member_id`는 M7, 복습 상태 필드는 M8에서 추가. `memo`는 ERD 표에 없지만 기능 범위에 있어서 포함
  - `CardRepository`: `JpaRepository<Card, Long>` 상속
  - `CardService`: `findAll()`, `create(categoryId, expression, meaning, example, memo)`. `CategoryRepository`도 주입받아 카테고리를 찾은 뒤 카드를 생성
  - `CardController`: 목록 조회 `GET /api/cards`, 생성 `POST /api/cards`(요청은 `CardCreateRequest` record)
  - `card.http` 작성, 여기까지 커밋
- 확인한 것
  - 앱 실행 시 `create table card (...)`와 `foreign key (category_id) references category (id)` 로그 확인
  - `Found 2 JPA repository interfaces` 로그 확인
  - `GET /api/cards` → `[]`
  - `POST /api/categories` → `{"name": "영화", "id": 2}` → `POST /api/cards`(categoryId 2) → 200, 응답에 `category`(이름 포함)·`createdAt`·`id: 1` 포함 → `GET /api/cards` 목록에 1번 포함
- 배운 것
  - `@ManyToOne` + `@JoinColumn(name = "category_id")`: 카드 여러 장이 카테고리 하나에 속함. card 테이블에 `category_id` 칸이 생기고 외래키로 연결됨
  - `@Column`에서 `nullable = false`를 빼면 비워둘 수 있는 선택 항목이 됨
  - 필드 이름 `createdAt`은 DB에서 `created_at` 칸이 됨. 값은 생성자의 `LocalDateTime.now()`가 넣음
  - getter는 ⌘N → Getter로 자동 생성
  - 생성자는 만드는 코드가 아니라 건네받는 입구. 스프링이 `CategoryRepository`를 하나만 만들어 두고 필요한 클래스마다 같은 것을 건네줌. `CategoryService`와 `CardService`가 둘 다 받아도 중복이 아님
  - 클래스는 자기 안에 선언된 이름만 쓸 수 있어서, 필요한 것은 자기 필드와 생성자로 따로 받아야 함
  - 파일 첫 줄의 `package`는 그 파일의 소속. 같은 패키지의 클래스는 import 없이 쓰고, 다른 패키지(`category`)의 클래스는 import가 필요
  - 요청에는 카테고리 번호(`categoryId`)만 받고, Service에서 번호로 `Category`를 찾아 카드에 연결
  - 500 Internal Server Error: 서버 안에서 처리 중 오류가 났다는 뜻. 실제 원인은 IntelliJ 콘솔에 찍힘
- 막혔던 것 / 해결
  - `CardService` 생성자 괄호 안에 `CategoryRepository categoryRepository` 누락 → 매개변수 추가
  - `create` 메서드에 `return` 누락 → `return cardRepository.save(card);` 추가
  - `CardController`에 `package` 줄이 없어 빨간 줄 → 첫 줄에 `package` 추가, 불필요한 import 삭제
  - `POST /api/cards`에 500 → 없는 `categoryId`를 보내서 발생(1번 카테고리는 M1에서 삭제함). 카테고리를 먼저 만들고 그 id로 요청해 해결
- 다음 할 일: 카드 한 장 조회(`GET /api/cards/{id}`) → 수정 → 삭제

## 2026-12-05 (M2) Card CRUD - 한 장 조회·수정·삭제, 완료
- 한 것
  - 한 장 조회 `GET /api/cards/{id}` → `findById()`
  - 수정 `PUT /api/cards/{id}` → `Card.update()`, `CardService.update()`, 요청은 `CardUpdateRequest`(record)
  - 삭제 `DELETE /api/cards/{id}` → `delete()`
  - M2 마무리 커밋
- 확인한 것
  - `GET /api/cards/1` → 200, 카드 한 장
  - `PUT /api/cards/1` → 200, 내용 변경. `id`와 `createdAt`은 그대로
  - `DELETE /api/cards/1` → 200(본문 없음), 이어서 `GET /api/cards` → `[]`
- 배운 것
  - `@GetMapping`이 두 개여도 주소가 다르면 겹치지 않음. `/api/cards`는 목록, `/api/cards/{id}`는 한 장
  - `new Card(...)`는 새로 만드는 것, `card.update(...)`는 찾아온 것을 바꾸는 것. 수정에서는 `new`를 쓰지 않음
  - 앞에 타입이 붙은 `Card card = ...`는 이름을 새로 만드는 선언. 한 메서드 안에서 같은 이름을 두 번 만들 수 없음
  - 메서드를 부를 때 괄호 안은 받는 쪽 선언(`update(Long id, Long categoryId, ...)`)을 보고 같은 순서로 맞춤. 재료는 이 메서드가 받은 `id`와 `request`
  - 수정할 때 `createdAt`(만든 시각)은 바꾸지 않음
  - 새 파일에 코드를 붙여넣을 때 첫 줄 `package`는 남겨야 함
- 막혔던 것 / 해결
  - `CardService.update`에서 바꾸는 줄을 `Card card = new Card(...)`로 작성 → `card.update(...)`로 수정
  - Controller에서 `cardService.update(Card)` → 클래스 이름은 값이 아님. `id`와 `request`에서 꺼낸 값 여섯 개로 수정
  - `CardUpdateRequest`에 `package` 줄이 없어 Controller에 빨간 단어 → `package` 줄 추가
- 개선할 점 (M4에서)
  - 없는 id를 조회·수정·삭제하면 500 → 404로 응답하도록 변경
  - 카드가 남아 있는 카테고리를 삭제하면 외래키 때문에 오류 발생 → 처리 방법 정하기
- 다음 할 일: M3 카드 목록 페이징 + 카테고리별 필터

## 2026-12-09 ~ 12-11 (M3) Card 목록 조회 - 페이징·카테고리별 필터, 완료
- 한 것
  - 목록 조회에 페이징 적용: `GET /api/cards?page=0&size=2`. Controller와 Service의 `findAll`이 `Pageable`을 받아 `Page<Card>`를 반환
  - 페이징 응답 형식 변경: `spring.data.web.pageable.serialization-mode: via-dto` 설정 (경위는 `TROUBLESHOOTING.md` 1번)
  - 카테고리별 필터: `GET /api/cards?categoryId=2`. `CardRepository`에 `findByCategoryId(categoryId, pageable)` 추가, Service는 `categoryId`가 없으면 전체를, 있으면 해당 카테고리만 조회, Controller는 `@RequestParam(required = false)`로 받음
  - 설정 보안 정리: DB 비밀번호를 `.env`로 분리. `.gitignore`에 `.env` 추가, `compose.yaml`과 `application.yaml`은 `${MYSQL_PASSWORD}`를 참조하도록 변경, 비밀번호 교체 후 DB 재생성, `.env.example` 추가
  - `TROUBLESHOOTING.md` 작성 시작
- 확인한 것
  - `GET /api/cards?page=0&size=2` → `content`에 2장, `totalElements: 5`, `totalPages: 3`
  - `via-dto` 적용 후 `PageImpl` 경고가 사라지고 응답이 `content` + `page` 구조로 바뀜
  - `GET /api/cards?categoryId=2` → 여행 카드 2장(id 4, 5), `totalElements: 2`
  - 로그의 SQL에 `limit ?, ?`와 `count` 쿼리가 찍힘. 페이징이 DB에서 처리됨
  - `.env` 분리 후 앱이 새 비밀번호로 DB에 접속, 공개 저장소의 현재 파일에 비밀번호가 남지 않음
- 배운 것
  - `Pageable`은 주소의 `page`·`size`를 스프링이 담아주는 요청 정보, `Page<Card>`는 목록에 전체 개수와 페이지 수가 함께 담긴 결과
  - `JpaRepository`에 `findAll(pageable)`이 이미 있어서 Repository를 고치지 않아도 페이징이 됨
  - `page`는 0부터 시작하고, `size`를 주지 않으면 기본값 20
  - 파생 쿼리 `findByCategoryId`: 메서드 이름만으로 "category의 id가 같은 카드"라는 조건이 만들어짐
  - `@RequestParam`은 물음표 뒤의 값(`?categoryId=2`), `@PathVariable`은 경로 안의 값(`/api/cards/1`). `required = false`면 생략할 수 있고 그때 값은 null
  - `if (categoryId == null)`로 조건이 없을 때와 있을 때를 나눔
  - DTO는 데이터를 주고받는 전용 객체. `via-dto`는 `Page`를 응답 전용 객체로 옮겨 담아 내보낸다는 뜻
  - Docker Compose는 `.env`를 자동으로 읽지만 Spring은 읽지 않음. `spring.config.import: optional:file:.env[.properties]`가 필요
  - 컨테이너는 일회용이고 데이터는 볼륨에 있음. MySQL 비밀번호는 볼륨을 처음 만들 때만 설정되므로, 바꾸려면 `docker compose down -v` 후 다시 만들어야 함
  - 앱을 재실행해도 DB 데이터는 유지됨
  - 컴파일 오류의 `required` / `found`는 받는 쪽이 요구하는 것과 실제로 넘긴 것의 차이
  - ⌘P로 메서드가 받는 매개변수를 확인할 수 있음
- 막혔던 것 / 해결
  - `Pageable`에 빨간 줄 → import 누락. `org.springframework.data.domain.Pageable`을 import (`java.awt.print` 것과 혼동 주의)
  - Service만 바꾸고 Controller를 바꾸지 않아 컴파일 오류 → Controller의 `findAll`도 `Pageable`을 받아 넘기도록 수정
  - `cardService.findAll([pageable])` → 대괄호 제거
  - Service의 두 `return`을 똑같이 써서 필터가 동작하지 않음 → 아래쪽을 `findByCategoryId(categoryId, pageable)`로 수정
  - Controller에서 `categoryId`를 받고도 Service에 넘기지 않음 → `findAll(categoryId, pageable)`로 수정
  - `application.yaml`의 `password`만 `${MYSQL_PASSWORD}`로 바꾸면 될 것으로 생각 → Spring은 `.env`를 자동으로 읽지 않아 `config.import` 추가
  - `docker compose` 실행 시 `failed to connect to the docker API` → Docker Desktop이 꺼져 있었음. 실행 후 해결
- 개선할 점
  - 목록 조회 시 카테고리를 따로 조회하는 쿼리가 추가로 나감 → 카테고리 수만큼 늘어나는지 확인 후 개선
  - 응답으로 `Card` 엔티티를 그대로 반환 중 → M4에서 응답 DTO 분리 검토
- 다음 할 일: 목록 조회 쿼리 수 확인 → M4 입력 검증 + 예외 처리

## 2. 카드 목록 조회에서 N+1 쿼리 발생

- 날짜: 2026-12-09 발견, 2026-12-18 확인 및 해결
- 환경: Spring Boot 4.2.0, Spring Data JPA 4.2.0, Hibernate 7.4

### 상황

카드 목록 조회 API의 응답은 정상이었지만, 실행 로그의 SQL(`show-sql`)을 보니 카드를 가져오는 쿼리 뒤에 카테고리를 조회하는 쿼리가 따로 나가고 있었다. 페이징을 적용하던 날 처음 봤는데, 당시에는 카테고리가 1개뿐이라 1번만 나가서 문제인지 판단할 수 없었다. 카테고리를 2개로 늘린 뒤 다시 확인했다.

```
select ... from card c1_0 limit ?, ?
select c1_0.id, c1_0.name from category c1_0 where c1_0.id=?
select c1_0.id, c1_0.name from category c1_0 where c1_0.id=?
```

### 원인 확인

테스트 데이터(카테고리 2개, 카드 5장: 영화 3장, 여행 2장)로 요청별 쿼리 수를 셌다.

| 요청 | 결과에 포함된 카테고리 | 카테고리 조회 쿼리 |
|---|---|---|
| `GET /api/cards?page=0&size=2` | 영화 | 1번 |
| `GET /api/cards?categoryId=2` | 여행 | 1번 |
| `GET /api/cards` | 영화, 여행 | 2번 |

카테고리 조회 쿼리 수가 결과에 포함된 카테고리 종류 수와 같았다. 카드 목록 쿼리 1번에 카테고리 쿼리 N번이 따라붙는 N+1 문제다.

`Card.category`는 `@ManyToOne`이고 기본 로딩 방식은 즉시 로딩(EAGER)이다. 목록 쿼리는 카드만 가져오고, 그 뒤 각 카드의 카테고리를 채우기 위해 카테고리마다 별도 쿼리가 실행된다. 한 페이지에 카테고리가 20종류 섞여 있으면 요청 한 번에 쿼리가 21번 나간다.

### 검토한 방법

| 방법 | 내용 | 판단 |
|---|---|---|
| A. `@EntityGraph` | Repository 메서드에 어노테이션으로 "category를 함께 조회"하도록 지정 | 선택 |
| B. fetch join | `@Query`로 JPQL을 직접 쓰고 `join fetch` 사용 | 쿼리를 직접 작성하고 관리해야 함 |

둘 다 연관된 엔티티를 한 쿼리로 함께 가져오는 같은 해결책이다. A를 선택한 이유는 쿼리를 직접 쓰지 않아도 되고, 기존 파생 쿼리 메서드(`findByCategoryId`)를 그대로 유지할 수 있기 때문이다.

### 해결

`CardRepository`의 목록 조회 메서드 두 개에 `@EntityGraph`를 적용했다.

```java
public interface CardRepository extends JpaRepository<Card, Long> {

    @Override
    @EntityGraph(attributePaths = "category")
    Page<Card> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Card> findByCategoryId(Long categoryId, Pageable pageable);
}
```

`findAll(Pageable)`은 `JpaRepository`가 제공하는 메서드라서, 어노테이션을 붙이기 위해 인터페이스에 다시 선언했다.

### 결과

같은 요청 세 개로 전후 쿼리 수를 비교했다.

| 요청 | 변경 전 | 변경 후 |
|---|---|---|
| `GET /api/cards` | 3개 (카드 1 + 카테고리 2) | 1개 |
| `GET /api/cards?page=0&size=2` | 3개 (카드 1 + 카테고리 1 + count 1) | 2개 (카드 1 + count 1) |
| `GET /api/cards?categoryId=2` | 2개 (카드 1 + 카테고리 1) | 1개 |

변경 후에는 카드 쿼리 안에서 카테고리를 함께 가져온다.

```
select c1_0.id, c1_0.category_id, c2_0.id, c2_0.name, ...
from card c1_0
join category c2_0 on c2_0.id=c1_0.category_id
limit ?, ?
```

카테고리 종류가 늘어도 쿼리 수는 늘지 않는다. count 쿼리는 전체 개수(`totalElements`)를 구하는 것으로, 페이징에 필요한 쿼리다.

### 배운 점

- 응답이 정상이어도 실행된 SQL을 봐야 알 수 있는 문제가 있다. 목록 조회를 만들면 요청 한 번에 쿼리가 몇 번 나가는지 로그로 확인한다.
- 데이터가 적을 때는 드러나지 않는다. 카테고리가 1개일 때는 추가 쿼리가 1번뿐이라 문제로 보이지 않았고, 2개로 늘려서야 확인할 수 있었다.
- N+1의 해결 방향은 연관된 것을 한 쿼리로 함께 가져오는 것이다. `@EntityGraph`와 fetch join은 그 방법의 두 가지 형태다.