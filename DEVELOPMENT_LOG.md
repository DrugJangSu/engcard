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
- 12-18 추가: 목록 조회의 N+1 쿼리 확인 및 해결 (`TROUBLESHOOTING.md` 2번)
- 다음 할 일: 목록 조회 쿼리 수 확인 → M4 입력 검증 + 예외 처리


## 2026-12-19 (M4) 입력 검증 + 예외 처리, 완료
- 한 것
  - 없는 대상 요청 시 404 응답: `NotFoundException`을 만들어 Service 7곳의 `IllegalArgumentException`을 교체, `GlobalExceptionHandler`(`@RestControllerAdvice`)에서 404와 공통 형식 `ErrorResponse(status, message)`로 응답 (경위는 `TROUBLESHOOTING.md` 3번)
  - 입력 검증: 요청 record 4개에 `@NotBlank`·`@NotNull`, Controller의 생성·수정 메서드에 `@Valid` 적용. `MethodArgumentNotValidException`을 받아 400과 지정한 문구로 응답
  - 성공 응답 코드 정리: 생성은 201(`CREATED`), 삭제는 204(`NO_CONTENT`)
  - 카드가 있는 카테고리 삭제 시 409 응답: `ConflictException` 추가, `CardRepository.existsByCategoryId`로 삭제 전에 확인 (경위는 `TROUBLESHOOTING.md` 4번)
- 확인한 것
  - `GET /api/cards/999` → 500에서 404 "카드를 찾을 수 없습니다. id=999"로 변경
  - 없는 카테고리로 카드 생성 → 별도 코드 없이 404 "카테고리를 찾을 수 없습니다. id=999"
  - 이름이 빈 카테고리 생성 → 검증 전에는 200으로 저장됨, 검증 후 400 "카테고리 이름은 필수입니다."이고 `insert` 쿼리가 실행되지 않음
  - 표현이 빈 카드 생성·수정 → 400 "표현은 필수입니다."
  - 카테고리·카드 생성 → 201, 삭제 → 204(본문 없음)
  - 카드가 있는 카테고리 삭제 → 500에서 409로 변경, `delete` 쿼리가 실행되지 않음
- 배운 것
  - 상태 코드는 누구의 문제인지 알려줌. 4xx는 요청한 쪽, 5xx는 서버 쪽
  - 400은 요청 내용이 잘못됨, 404는 대상이 없음, 409는 요청은 올바르지만 현재 상태와 충돌, 204는 성공했고 돌려줄 내용이 없음
  - 예외도 클래스. `extends RuntimeException`을 붙인 클래스만 `throw`할 수 있음
  - 예외에서 하는 일은 세 가지: 만든다(`class ... extends RuntimeException`), 던진다(`throw new ...("문구")`), 받는다(`@ExceptionHandler(....class)`)
  - 던질 때는 `new 예외이름("문구")`, 받을 때는 `메서드(예외이름 e)`. 이름표 `e`는 받을 때만 붙임
  - `@RestControllerAdvice`는 모든 컨트롤러의 예외를 한 곳에서 처리하게 함. 클래스 이름이 아니라 이 표시가 역할을 만듦
  - 검증은 규칙(`@NotBlank`)과 검사 지시(`@Valid`)가 둘 다 있어야 동작함
  - `@NotBlank`는 문자열 전용(null·빈 문자열·공백 거절), 숫자에는 `@NotNull`
  - 매개변수 앞의 표시는 쉼표 전까지 바로 뒤의 매개변수 하나에만 적용됨
  - 어떤 예외를 처리해야 하는지는 로그가 알려줌. 먼저 실패시켜 보고 → 로그에서 예외 이름을 읽고 → 그 이름으로 처리 코드를 만듦. 처리한 뒤에는 로그에 그 줄이 나오지 않으므로 순서가 중요
  - 스택 트레이스는 첫 줄(무슨 일인지)과 `at io.github.drugjangsu...`로 시작하는 줄(내 코드의 어디인지)만 보면 됨
  - `Connection refused :8080`은 Spring 앱이 꺼져 있다는 뜻. MySQL 컨테이너(3307)와는 별개
  - `git reset --soft origin/main`은 파일은 그대로 두고 커밋 기록만 원격 지점으로 되돌림
- 막혔던 것 / 해결
  - 예외 클래스만 만들고 요청했더니 계속 500 → 받는 쪽(`GlobalExceptionHandler`)을 아직 만들지 않았음. 만든 뒤 404
  - `@ExceptionHandler(???.class)` → 그 메서드가 매개변수로 받는 예외 이름과 같은 것을 넣음
  - 400 자리에 `HttpStatus.BAD_GATEWAY`(502)를 넣음 → `BAD_REQUEST`로 수정. 이름이 비슷해도 숫자를 확인
  - `CardController.update`에서 `@Valid`를 `id` 앞에 붙여 수정 요청의 검증이 동작하지 않음 → `@RequestBody` 앞으로 이동. 컴파일은 되고 수정 요청을 직접 보내 봐야 드러남
  - `handleConflict` 위에 `@ExceptionHandler`·`@ResponseStatus`를 빠뜨림 → 두 줄 추가
  - `throw new Exception e("...")` → `throw new ConflictException("...")`로 수정
  - 푸시 거부(`ahead 1, behind 1`) → 커밋 창의 수정(Amend)이 켜져 있어 이미 올린 커밋이 고쳐 쓰였음. `git reset --soft origin/main`으로 풀고 새 커밋으로 다시 올림
- 개선할 점
  - 검증 오류가 여러 개여도 첫 번째 문구만 응답함 → 필요해지면 목록으로 반환
  - 글자 수 제한(`@Size`)이 없어 길이를 넘기면 DB 오류가 남 → M5에서 테스트와 함께 추가
  - 응답으로 엔티티를 그대로 반환 중 → M7에서 응답 DTO 분리
- 다음 할 일: M5 테스트 코드 (서비스 단위 테스트, MockMvc 컨트롤러 테스트)


## 2026-12-19 (M5) 테스트 코드, 완료
- 한 것
  - API 테스트(MockMvc) 5개: 없는 카드 조회 404, 표현이 빈 카드 생성 400, 카드 생성 201, 표현 200자 초과 400, 카드가 있는 카테고리 삭제 409
  - 서비스 단위 테스트 1개: `CategoryService.delete`가 카드가 있으면 `ConflictException`을 던지고 삭제를 호출하지 않는지 확인 (Mockito)
  - 테스트 클래스에 `@Transactional`을 붙여 테스트가 만든 데이터가 끝나면 롤백되게 함
  - 요청 필드 글자 수 제한 추가: `@Size`로 표현 200자, 뜻·예문·메모 500자, 카테고리 이름 25자 (엔티티의 컬럼 길이와 일치)
- 확인한 것
  - `./gradlew test` → 테스트 7개 모두 통과
  - 기대 문구를 일부러 틀리게 적으면 실패하고, "필요"와 "실제"가 함께 출력됨
  - `@Transactional` 없이 카드 생성 테스트를 돌리면 카드 수가 5 → 6으로 늘고, 붙인 뒤에는 다시 돌려도 6 그대로
  - `@Size`를 넣기 전에는 201자 테스트가 `Data too long for column 'expression'`으로 실패, 넣은 뒤 통과하고 `insert` 쿼리가 실행되지 않음
  - 서비스 단위 테스트는 Spring과 DB 없이 실행됨
- 배운 것
  - 테스트는 서버가 오류를 냈는지가 아니라, 내가 적은 예상과 실제 결과가 같은지를 봄. 404가 올바른 동작이면 404를 기대하는 테스트가 통과함
  - `BUILD SUCCESSFUL`은 실행한 테스트가 모두 통과, `BUILD FAILED`는 하나 이상 실패. `N tests completed, M failed`로 개수를 확인
  - MockMvc는 요청 전달 부분만 가짜. Controller·Service·Repository·DB는 실제로 실행됨. 그래서 8080에 앱을 켜 두지 않아도 테스트가 돌아감
  - `mockMvc.perform(get/post/delete(...))`로 요청, `.andExpect(status().isXxx())`로 상태 코드, `.andExpect(jsonPath("$.message").value(...))`로 응답 내용을 확인
  - 본문이 있는 요청은 `.contentType(MediaType.APPLICATION_JSON)`과 `.content("""...""")`를 붙임
  - 테스트는 준비 → 실행 → 확인 세 부분으로 나뉨
  - 통과했다고 원하는 것을 확인했다는 보장은 없음. 주소를 `/api`로 잘못 적어도 "그런 주소 없음" 404로 통과함. 상태 코드와 함께 문구까지 확인해야 걸러짐
  - 내 DB에 우연히 있는 데이터(`categoryId: 1`)에 기대면 데이터가 바뀔 때 테스트가 깨짐. 필요한 데이터는 테스트 안에서 직접 만들고, `getId()`로 번호를 꺼내 씀
  - 테스트를 먼저 쓰고 실패를 본 뒤 기능을 넣으면, 아직 없는 기능을 테스트가 짚어 줌
  - 서비스 단위 테스트: `@Mock`은 가짜, `@InjectMocks`는 가짜를 넣어 만든 진짜 Service, `when(...).thenReturn(...)`은 가짜의 대답 지정, `assertThrows`는 예외가 터지는지, `verify(..., never())`는 호출되지 않았는지 확인
  - API 테스트는 전체가 이어지는지를 보고(느림, 실제와 가까움), 단위 테스트는 판단 로직만 봄(빠름, DB 불필요)
  - `@Size`는 값이 null이면 검사하지 않음. 선택 항목에는 `@Size`만 붙임
  - 한 필드에 표시를 여러 개 붙일 수 있음 (`@NotBlank` + `@Size`)
  - Gradle 결과의 `executed` / `up-to-date`로 코드가 실제로 다시 컴파일됐는지 알 수 있음
- 막혔던 것 / 해결
  - 주소를 `get("/api")`로 적음 → `/api/cards/999`로 수정. 통과는 했지만 엉뚱한 404를 확인하고 있었음
  - `CategoryApiTest`에 빨간 줄이 여러 개 → 붙여넣으면서 맨 위 `package` 줄이 지워졌음. 추가 후 해결. 새 파일에는 첫 줄을 남기고 그 아래에 붙여넣기
  - `@Transactional`을 붙이기 전에 만든 테스트 카드가 DB에 남음 → 직접 삭제
  - `@Size`를 `expression`에만 붙이고 커밋 → 나머지 필드 추가 후 별도 커밋. 커밋 전에 변경한 파일 목록을 확인
  - 단위 테스트에서 `assertThrows(NotFoundException.class, ...)` → 가짜가 "카테고리는 있고 카드도 있다"고 답하는 상황이므로 `ConflictException`으로 수정
- 개선할 점
  - 테스트가 개발용 DB(MySQL)를 함께 씀 → 테스트 전용 DB 분리 검토
  - `CardApiTest`의 일부 테스트가 `categoryId: 1`에 의존 → 테스트 안에서 카테고리를 만들어 쓰도록 변경
  - 수정(PUT) 요청과 카테고리 쪽 검증은 테스트가 없음
- 다음 할 일: M6 회원가입·로그인 (Spring Security + JWT)

## 2026-12-19 ~ 12-20 (M6) 회원가입·로그인 (Spring Security + JWT), 완료
- 한 것
  - `Member` 엔티티와 회원가입 API (`POST /api/auth/signup`, 201)
  - 비밀번호를 BCrypt로 암호화해서 저장, 응답은 `MemberResponse`로 내보내 비밀번호를 숨김
  - 이메일 중복 가입 시 409, 로그인 실패 시 401 (`UnauthorizedException`)
  - 로그인 API (`POST /api/auth/login`): 성공하면 JWT 발급 (jjwt 0.13.0, 유효 60분)
  - JWT 비밀 키는 `.env`의 `JWT_SECRET`에 두고 `application.yaml`에서는 `${JWT_SECRET}`으로 참조
  - Spring Security 도입: `/api/auth/**`는 공개, `/api/members/**`는 인증 필요, 나머지는 M7까지 공개
  - `JwtAuthenticationFilter`: `Authorization: Bearer 토큰` 헤더를 읽어 회원 번호를 등록
  - 내 정보 조회 API (`GET /api/members/me`): 토큰에서 꺼낸 회원 번호로 조회
  - 인증되지 않은 요청의 응답을 Spring 기본 403에서 공통 형식의 401로 변경
  - 테스트 4개 추가 (`AuthApiTest`): 가입 201과 비밀번호 미노출, 중복 이메일 409, 토큰 없이 조회 401, 토큰으로 조회 200
- 확인한 것
  - `./gradlew test` → 테스트 11개 모두 통과
  - 암호화 전에는 DB의 `password` 칸에 평문이 그대로 보였고, BCrypt 적용 후에는 `$2a$10$...`으로 저장됨
  - 발급된 토큰의 가운데 부분을 `base64 -d`로 풀면 `{"sub":"3","iat":...,"exp":...}`가 그대로 보임
  - Security 의존성만 추가하면 모든 요청이 401로 막힘
  - 같은 주소 `/api/members/me`가 토큰이 없으면 문 앞에서 막히고, 토큰이 있으면 통과함. 컨트롤러를 만들기 전에는 통과한 요청이 404였고, 만든 뒤 200
- 배운 것
  - 엔티티를 그대로 응답으로 내보내면 비밀번호까지 나감. 응답 전용 DTO로 내보낼 필드만 고름
  - BCrypt는 되돌릴 수 없는 변환. 로그인할 때는 풀어서 비교하지 않고 `passwordEncoder.matches(입력값, 저장값)`으로 확인
  - 로그인 실패는 "없는 이메일"과 "틀린 비밀번호"를 같은 문구로 응답. 다르게 답하면 가입된 이메일인지 알려 주게 됨
  - JWT는 `헤더.내용.서명` 세 부분. 내용은 누구나 읽을 수 있으니 비밀 정보를 넣지 않음. 서명은 비밀 키가 있어야 만들 수 있어 위조를 막음
  - 요청은 검사대(Security 필터) → 컨트롤러 순서로 지나감. 검사대에서 막히면 401/403, 통과했는데 받아줄 컨트롤러가 없으면 404
  - 필터는 직접 거절하지 않고 "누구인지"만 등록함. 거절은 `SecurityConfig`의 규칙이 함
  - Security 규칙은 위에서부터 읽고 처음 맞는 규칙이 적용됨
  - 401은 "누구인지 모름"(인증 실패), 403은 "누구인지는 알지만 권한 없음"(인가 실패). 401의 이름 Unauthorized는 실제로는 unauthenticated의 뜻
  - 검사대에서 거절된 요청은 컨트롤러에 닿지 않아 `GlobalExceptionHandler`가 잡지 못함. `authenticationEntryPoint`에서 응답을 직접 씀
  - `@AuthenticationPrincipal`로 필터가 등록한 회원 번호를 컨트롤러에서 받음. 주소에 번호를 적지 않으니 남의 번호를 넣을 수 없음
  - `.http` 파일의 `> {% client.global.set("token", ...) %}`로 로그인 응답의 토큰을 저장하고 `{{token}}`으로 꺼내 씀. 본문과의 사이에 빈 줄이 필요
  - `./gradlew test`는 앱(8080)은 꺼져 있어도 되지만 MySQL 컨테이너는 켜져 있어야 함
- 막혔던 것 / 해결
  - `Member` 생성자에서 `createdAt`을 넣지 않음 → `LocalDateTime.now()` 대입 추가
  - jjwt import가 빨간색 → `build.gradle` 수정 후 Gradle을 다시 불러오지 않았음. 코끼리 아이콘으로 해결
  - `application.yaml`의 `jwt:` 항목이 노란색 → 직접 만든 설정 이름이라 뜨는 경고. 오류 아님
  - `SecurityConfig`의 공개 주소를 `"/**"`로 적음 → 전부 열려서 테스트는 통과했지만 보호가 안 됨. `"/api/auth/**"`로 수정. 열려야 할 곳뿐 아니라 막혀야 할 곳이 막히는지도 확인해야 함
  - 푸시 거부 → 커밋 창의 수정(Amend)이 켜져 있어 이미 올린 커밋을 고쳐 썼음. `git reset --soft origin/main` 후 새 커밋으로 해결. 수정은 꺼 두기
  - 테스트에서 `"Bearer " + member`로 적음 → 컴파일은 되지만 객체가 글자로 바뀌어 틀린 토큰이 됨. `token`으로 수정
  - 401을 기대하는 테스트에 `isNotFound()`(404)를 적음 → `isUnauthorized()`로 수정
- 개선할 점
  - 로그인 실패 응답 시간이 "없는 이메일"(약 11ms)과 "틀린 비밀번호"(약 91ms)에서 다름. 문구는 같아도 시간으로 가입 여부를 추측할 수 있음
  - 잘못되거나 만료된 토큰을 보낸 경우의 테스트가 없음
  - 401 응답의 JSON을 `SecurityConfig` 안에 문자열로 직접 씀 → `ErrorResponse`를 쓰도록 정리 검토
  - 토큰 만료 후 재발급(리프레시 토큰), 로그아웃은 없음
- 다음 할 일: M7 사용자별 데이터 분리 (카드·카테고리 API에 인증 적용, "내 데이터만" 조회)

## 2026-12-20 ~ 12-26 (M7) 사용자별 데이터 분리, 완료
- 한 것
  - 카드·카테고리 API에 인증 적용: `/api/auth/**`만 공개하고 나머지는 모두 로그인 필요 (`anyRequest().authenticated()`)
  - `Category`, `Card`에 소유 회원(`member`) 추가. 생성할 때 토큰에서 꺼낸 회원을 주인으로 기록
  - 기존 데이터(카테고리 2개, 카드 5장)는 DB에서 직접 `member_id` 칸을 추가하고 회원 3번으로 채움
  - 목록은 내 것만 조회 (`findByMemberId`), 한 건 조회·수정·삭제는 내 것만 가능 (`findByIdAndMemberId`)
  - 남의 것을 요청하면 403이 아니라 404로 응답
  - 카드를 만들거나 수정할 때 카테고리도 내 것인지 확인 (남의 카테고리에는 넣을 수 없음)
  - 카드·카테고리 응답을 엔티티 대신 응답 DTO(`CardResponse`, `CategoryResponse`)로 변경
  - 테스트 5개 추가: 카테고리 목록은 내 것만, 남의 카테고리 수정 404, 카드 목록은 내 것만, 남의 카드 조회 404, 내 카드 삭제 204
  - `.http` 파일의 모든 요청에 `Authorization` 헤더 추가, 두 번째 회원용 요청 추가
- 확인한 것
  - `./gradlew test` → 테스트 16개 모두 통과
  - 접근 규칙을 바꾸자 기존 테스트 5개가 401로 실패했고, 요청에 토큰을 넣자 다시 통과
  - 고치기 전: 카테고리를 하나도 만들지 않은 두 번째 회원에게 첫 번째 회원의 카테고리 3개가 보였고, 번호만 알면 이름도 바꿀 수 있었음
  - 고친 뒤: 같은 주소·같은 번호인데 주인의 토큰이면 200, 다른 회원의 토큰이면 404
  - 카드 목록 SQL에 `where c1_0.member_id=?` 조건이 붙음
  - 응답의 항목 순서가 레코드에 적은 순서(`id`부터)로 바뀜
- 배운 것
  - 회원 번호는 요청 본문이 아니라 토큰에서 받음. 본문은 보내는 사람이 마음대로 적을 수 있어 남의 번호를 넣을 수 있음
  - 목록에서 숨기는 것만으로는 보호가 안 됨. 번호는 차례로 붙으므로 수정·삭제 주소에 직접 넣어 볼 수 있음
  - 남의 것에 404로 답하면 "없는 번호"와 "남의 번호"를 구분할 수 없음. 403은 그 번호가 존재한다는 사실을 알려 줌
  - 기본을 "잠금"으로 두고 열 곳만 지정하면, 새 API를 만들 때 여는 것을 깜빡해도 바로 드러남. 반대로 잠그는 것을 깜빡하면 아무도 모름
  - 데이터가 있는 테이블에 필수 칸을 추가할 때는 칸 추가(비어도 됨) → 기존 데이터 채우기 → 필수로 변경 순서
  - 테스트가 실패하면 "코드가 틀렸나, 테스트가 낡았나"를 먼저 가림. 접근 규칙을 바꿨을 때는 테스트가 낡은 쪽이었음
  - 테스트의 "확인"에 적는 값은 준비한 상황에서 직접 계산한 예상값. 0을 넣어 보니 "필요: 0, 실제: 1"로 실패함
  - 테스트 준비에 "보이면 안 되는 데이터"를 함께 넣어야, 조건이 빠졌을 때 결과가 달라져 실패함
  - `@BeforeEach`는 각 테스트 직전에 실행됨. 여러 테스트가 쓰는 값은 필드로, 한 테스트만 쓰는 값은 그 안의 지역 변수로 둠
  - 엔티티를 그대로 응답으로 내보내면 getter를 추가할 때 응답도 바뀜. 응답 DTO로 "내보낼 것"을 고정하고, 변환 코드는 `from` 메서드 한곳에 모음
  - `CategoryResponse::from`은 `category -> CategoryResponse.from(category)`를 줄여 쓴 것
  - 로그인은 토큰을 받는 일이고, `Authorization` 헤더는 토큰을 내미는 일. 서버는 이전 요청을 기억하지 않으므로 요청마다 실어 보내야 함
  - `./gradlew test`는 켜져 있는 앱과 별개로 테스트용 앱을 새로 띄움. `.http`로 확인할 때는 코드를 고친 뒤 앱을 재실행해야 함
- 막혔던 것 / 해결
  - `CardService`에 `cardRepository.findAll(pageable)`이 남아 다른 회원의 카드가 조회됨, 컨트롤러에서 `delete(id, memberId)`로 인자 순서가 뒤바뀜 → TROUBLESHOOTING.md 5번에 정리
  - `"member_id"`에 빨간 표시 → IntelliJ가 테이블 구조를 예전 것으로 기억해서 생긴 표시. 코드 오류가 아니었고, 앱을 실행해 보는 것으로 판정
  - 필드 타입을 소문자로 적음 (`memberRepository memberRepository`) → 그 필드를 쓰는 곳까지 함께 빨개짐. 타입은 대문자로 시작
  - `request.memberId()` → 요청 본문에 없는 값. 파라미터로 받은 `memberId`를 그대로 씀
  - 401이 계속 나옴 → 원인이 세 가지였음. 토큰 만료(60분), 요청에 `Authorization` 줄이 없음, IntelliJ 재시작으로 저장된 `{{token}}`이 사라짐
  - 테스트의 "남의 카드"를 `member`로 만듦 → 내 카드가 되어 200이 나와 실패. `other`로 수정
  - 조각을 붙여넣다가 필드와 메서드 머리가 중복됨 (`token`, `mockMvc`) → "already defined" 오류. 중복된 쪽을 삭제
  - 반환 타입은 `Category`인데 `CategoryResponse`를 돌려줌 → 빨간 줄이 뜬 자리가 아니라 메서드 첫 줄이 원인
  - 조회 메서드에 `cardRepository.deleteAll(...)`이 들어감 → 컴파일 오류로 실행되지는 않음. IDE가 제안하는 수정은 내용을 읽고 고름
  - 테스트를 고치기 전에 "Update"라는 메시지로 커밋 → 그 시점의 코드는 테스트가 컴파일되지 않음. 커밋은 테스트 통과 후에, 메시지는 내용을 적어서
- 개선할 점
  - DB 구조 변경을 터미널에서 직접 실행해서 저장소에 기록이 남지 않음 → 변경 이력을 파일로 관리하는 도구(Flyway 등) 검토
  - 테스트가 개발용 DB를 함께 씀 → 테스트 전용 DB 분리 검토 (M5에서 이월)
  - 카드 수정, 남의 카테고리에 카드 생성, 남의 카테고리 삭제는 테스트가 없음
  - 카드·카테고리를 만들 때마다 회원을 한 번 더 조회함
  - `CardApiTest`의 400 테스트 두 개는 여전히 `"categoryId": 1`을 씀. 검증에서 먼저 걸려 통과하지만 테스트 안에서 만든 값으로 바꾸는 편이 안전
- 다음 할 일: M8 복습 로직 (SM-2 계산, ReviewLog, "오늘의 복습" 조회)


## 2026-12-27 ~ 12-31 버그 재현 확인 + 빠진 테스트 추가
- 한 것
  - 의심되던 버그 3개를 `eb-check.http`로 실제 서버에 요청해 재현 (수정은 M7.5에서)
  - 테스트 27개 추가: 카드 8, 카테고리 7, 로그인·토큰 9, `JwtProvider` 단위 테스트 3
  - 기존 400 테스트 두 개의 `"categoryId": 1`을 테스트가 직접 만든 카테고리로 변경
- 확인한 것
  - `./gradlew test` → 테스트 43개 모두 통과
  - 깨진 JSON, 없는 주소, 지원하지 않는 메서드에 400·404·405가 아니라 401이 나옴
  - 한글 25자 비밀번호로 가입하면 BCrypt의 72바이트 제한에 걸려 예외가 나고, 응답은 401로 나옴
  - 추가한 테스트에서는 서비스 코드의 새 버그가 나오지 않음
- 배운 것
  - 막히는 경우만 테스트하면 "무엇이든 막는 코드"도 통과함. 되는 경우를 짝으로 둠
  - 남의 것을 수정·삭제하는 테스트는 404뿐 아니라 데이터가 그대로인지도 확인
  - 기대값은 사람이 따로 적어 둔 약속이고, 실제 응답과 비교함. 그래서 코드가 잘못 바뀌면 알아챌 수 있음
  - 확인하는 줄이 없는 테스트는 아무것도 확인하지 않고 통과함
  - 한 테스트에서는 하나만 틀리게 만들어야 막힌 이유가 분명함
  - JWT는 비밀 키로 만든 서명과 만료 시간을 확인함. 키가 다르거나 시간이 지나면 `JwtException`
  - 단위 테스트는 Spring과 DB 없이 객체를 직접 만들어 확인하므로 빠름
- 막혔던 것 / 해결
  - 404를 기대했는데 실패 → 본문을 지우다 `Authorization` 줄까지 지워 401이 나온 것. 헤더를 다시 넣음
  - `assertTrue`에 빨간 줄 → 이름이 같은 Spring의 메서드를 import함. `org.junit.jupiter` 쪽으로 변경
  - IntelliJ의 import 제안을 받았더니 다른 테스트의 `MediaType.`이 사라짐 → 되돌림. 자동 수정은 다른 줄도 바꿀 수 있음
  - 메시지 한 글자가 달라 실패 → 원본 파일에서 복사해 붙여넣음
  - 다른 키 테스트에서 예외가 나지 않음 → 토큰을 만든 객체로 다시 읽고 있었음. 읽는 쪽을 다른 키로 변경
- 개선할 점
  - 테스트가 개발용 DB를 함께 씀 (M5에서 이월) → M7.5 다음에 분리
  - 카테고리 생성의 25자 제한은 테스트가 없음 (수정만 있음)
- 다음 할 일: M7.5 버그 수정


## 6. 깨진 JSON을 보냈는데 "로그인이 필요합니다"(401)가 나오는 문제

- 날짜: 2026-12-27 재현, 2027-01-01 해결 (M7.5)

### 문제 / 상황

코드를 점검하다가 처리기가 없는 오류의 응답이 이상할 수 있다는 의심이 들어, 실제 앱에 잘못된 요청을 보내 봤다. 올바른 토큰을 넣었는데도 전부 401이 나왔다. 토큰이 필요 없는 로그인 API도 마찬가지였다.

| 요청 | 기대한 응답 | 실제 응답 |
|---|---|---|
| 없는 주소 | 404 | 401 로그인이 필요합니다. |
| 지원하지 않는 메서드 | 405 | 401 |
| 깨진 JSON | 400 | 401 |
| 로그인 API에 깨진 JSON | 400 | 401 |

요청을 잘못 보낸 사람은 로그인이 문제라고 오해하게 된다.

### 원인

컨트롤러에서 처리하지 못한 오류는 서버가 `/error`로 요청을 다시 보내 응답을 만든다. 이때도 보안 규칙이 적용된다.

```
깨진 JSON → 400 결정 → /error로 다시 보냄 → 보안 규칙: 로그인 필요 → 401
```

- `anyRequest().authenticated()`의 "모든 요청"에는 오류 때문에 다시 들어온 요청도 포함된다.
- `JwtAuthenticationFilter`가 상속한 `OncePerRequestFilter`는 오류로 다시 들어온 요청에서는 실행되지 않는다. 그래서 올바른 토큰을 보냈어도 로그인하지 않은 요청이 된다.

12-20에 접근 규칙을 "기본 잠금"으로 바꾸면서 생긴 문제다. 그때는 없는 카드(404)처럼 `GlobalExceptionHandler`가 처리하는 오류만 확인했고, 이런 오류는 `/error`까지 가지 않아 멀쩡했다.

테스트 43개도 모두 통과하고 있었다. MockMvc는 실제 서버를 띄우지 않아서 `/error`로 다시 보내는 과정이 없기 때문이다.

### 검토한 방법

| 방법 | 판단 |
|---|---|
| `/error` 주소를 모두에게 허용 | 간단하지만, 밖에서 `/error`를 직접 호출하는 것까지 열린다. |
| 오류로 다시 들어온 요청만 허용 (`DispatcherType.ERROR`) | 필요한 경우만 열린다. **채택** |
| `/error`를 보안 필터에서 제외 | 응답에 보안 헤더가 붙지 않게 된다. |
| 모든 예외에 처리기를 추가 | 필터에서 난 오류는 처리기가 잡지 못해 구멍이 남는다. 응답 형식을 맞추는 용도로 따로 진행한다. |

### 해결

`SecurityConfig`의 규칙 맨 위에 한 줄을 추가했다.

```java
.authorizeHttpRequests(auth -> auth
        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
        .requestMatchers("/api/auth/**").permitAll()
        .anyRequest().authenticated())
```

### 결과

| 요청 | 변경 전 | 변경 후 |
|---|---|---|
| 없는 주소 | 401 | 404 |
| 카드 번호에 글자 (`/api/cards/abc`) | 401 | 400 |
| 지원하지 않는 메서드 | 401 | 405 |
| 깨진 JSON | 401 | 400 |
| `/error` 직접 호출 | 401 | 401 (그대로 막힘) |

토큰 없이 카드 목록을 조회하면 여전히 401이 나온다.

### 배운 점

- 접근 규칙을 바꾸면 정상 요청뿐 아니라 오류가 난 요청의 응답도 확인해야 한다.
- 테스트가 모두 통과해도 테스트 환경에 없는 과정은 확인되지 않는다. MockMvc로 볼 수 없는 것은 실제 앱에 요청해 봐야 한다.
- 열어야 할 때는 주소 전체보다 필요한 상황만 여는 편이 안전하다.