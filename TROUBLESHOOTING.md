# TROUBLESHOOTING

개발 중 실제로 겪은 문제와 해결 과정을 기록한다. 배운 개념과 단순 실수는 `DEVELOPMENT_LOG.md`에 따로 둔다.

## 1. 페이징 응답에서 `PageImpl` 직렬화 경고 발생

- 날짜: 2026-12-09 (M3 카드 목록 페이징)
- 환경: Spring Boot 4.2.0, Spring Data JPA 4.2.0

### 상황

카드 목록 조회(`GET /api/cards`)에 페이징을 적용하면서 Controller가 `Page<Card>`를 그대로 반환하게 했다. 요청은 200으로 정상 응답했지만, 콘솔에 다음 WARN 로그가 찍혔다.

```
WARN ... PageModule$WarningLoggingModifier : Serializing PageImpl instances as-is is not supported,
meaning that there is no guarantee about the stability of the resulting JSON structure!
	For a stable JSON structure, please use Spring Data's PagedModel
	(globally via @EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO))
```

### 원인

- `Page`의 구현체인 `PageImpl`은 Spring Data 내부에서 쓰는 타입이다. 이를 그대로 JSON으로 바꾸면 내부 구조가 응답에 그대로 드러난다.
- 실제 응답에 `pageable`, `sort`, `first`, `last`, `empty`처럼 클라이언트에 필요 없는 내부 정보까지 포함되어 있었다.
- Spring Data가 내부 구현을 바꾸면 응답 JSON의 모양도 함께 바뀔 수 있다. 즉 API 응답 형식이 보장되지 않는다. 공식 문서도 `Page`를 그대로 반환하는 방식을 권장하지 않는다.

### 검토한 방법

| 방법 | 내용 | 판단 |
|---|---|---|
| A. 전역 설정 | `spring.data.web.pageable.serialization-mode: via-dto` 한 줄 추가 | 선택 |
| B. Controller에서 변환 | 메서드마다 `Page`를 `PagedModel`로 감싸서 반환 | 페이징 API가 늘 때마다 같은 코드를 반복해야 함 |

A를 선택한 이유는 두 가지다. Controller 코드를 바꾸지 않아도 되고, 앞으로 추가될 페이징 응답에도 같은 형식이 자동으로 적용된다. 이 설정은 경고가 안내한 `pageSerializationMode = VIA_DTO`를 Spring Boot 속성으로 켜는 방법이다.

### 해결

`application.yaml`에 설정을 추가했다.

```yaml
spring:
  data:
    web:
      pageable:
        serialization-mode: via-dto
```

`via-dto`는 `Page`를 그대로 내보내지 않고, 모양이 고정된 응답 전용 객체(`PagedModel`)로 옮겨 담은 뒤 JSON으로 바꾼다는 뜻이다.

### 결과

같은 요청(`GET /api/cards?page=0&size=2`)으로 전후를 비교했다.

- 경고 로그가 더 이상 발생하지 않는다.
- 응답이 `content`와 `page` 두 부분으로 정리됐다.

변경 전 (카드 내용 생략)

```json
{
  "content": [ ... ],
  "empty": false,
  "first": true,
  "last": false,
  "number": 0,
  "numberOfElements": 2,
  "pageable": {
    "offset": 0,
    "pageNumber": 0,
    "pageSize": 2,
    "paged": true,
    "sort": { "empty": true, "sorted": false, "unsorted": true },
    "unpaged": false
  },
  "size": 2,
  "sort": { "empty": true, "sorted": false, "unsorted": true },
  "totalElements": 5,
  "totalPages": 3
}
```

변경 후

```json
{
  "content": [ ... ],
  "page": {
    "size": 2,
    "number": 0,
    "totalElements": 5,
    "totalPages": 3
  }
}
```

### 배운 점

- 200 응답이 나와도 WARN 로그는 확인해야 한다. 지금 동작하는지와 별개로, 앞으로 깨질 수 있는 지점을 알려 준다.
- 프레임워크 내부 타입을 API 응답으로 그대로 내보내면 응답 형식이 프레임워크 버전에 묶인다. 응답은 전용 구조(DTO)를 거쳐 내보내는 편이 안전하다.
- 같은 문제가 `Card` 엔티티를 그대로 응답하는 부분에도 남아 있다. M4에서 응답 DTO 분리를 검토한다.

### 참고

- Spring Data Commons 문서, Web support: https://docs.spring.io/spring-data/commons/reference/4.0/repositories/core-extensions-web.html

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


## 3. 없는 대상을 요청하면 500 응답이 나가는 문제

### 문제 / 상황

존재하지 않는 카드를 조회하거나, 없는 카테고리로 카드를 만들면 `500 Internal Server Error`가 응답됐다. 응답 본문에 이유가 없어서 요청한 쪽은 무엇이 잘못됐는지 알 수 없었다.

```
GET /api/cards/999

HTTP/1.1 500
{
  "timestamp": "2026-12-19T02:40:31.437Z",
  "status": 500,
  "error": "Internal Server Error",
  "path": "/api/cards/999"
}
```

### 원인

Service에서 대상을 찾지 못하면 `IllegalArgumentException`을 던졌는데, 이 예외를 받아서 응답으로 바꾸는 곳이 없었다. 처리되지 않은 예외는 스프링이 기본값인 500으로 응답한다. 이유("카드를 찾을 수 없습니다. id=999")는 서버 로그에만 남았다.

500은 "서버 고장"이라는 뜻인데, 실제로는 서버가 정상이고 요청한 번호가 없는 상황이므로 상태 코드도 틀렸다.

### 검토한 방법

| 방법 | 판단 |
|---|---|
| `IllegalArgumentException`을 통째로 404로 처리 | 범용 예외라 자바·라이브러리도 다른 상황에 사용한다. 관계없는 오류까지 404가 된다. |
| 컨트롤러 메서드마다 try-catch | 같은 코드가 메서드 수만큼 반복되고, 빠뜨리면 다시 500이 된다. |
| 전용 예외 + 전역 예외 처리 | "대상이 없다"만 골라서 한 곳에서 처리할 수 있다. **채택** |

### 해결

1. "찾는 대상이 없다"만을 뜻하는 `NotFoundException`을 만들고, Service 7곳의 `IllegalArgumentException`을 교체했다.
2. `@RestControllerAdvice`로 전역 예외 처리 클래스를 만들어 `NotFoundException`을 404와 공통 응답 형식(`ErrorResponse`)으로 바꿨다.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(NotFoundException e) {
        return new ErrorResponse(404, e.getMessage());
    }
}
```

### 결과

| 요청 | 변경 전 | 변경 후 |
|---|---|---|
| `GET /api/cards/999` | 500, 이유 없음 | 404, "카드를 찾을 수 없습니다. id=999" |
| `POST /api/cards` (categoryId 999) | 500, 이유 없음 | 404, "카테고리를 찾을 수 없습니다. id=999" |

두 번째 요청은 별도 코드 없이 같은 처리가 적용됐다. 서버 로그에도 더 이상 오류로 기록되지 않는다.

### 배운 점

- 상태 코드는 "누구의 잘못인가"를 알려준다. 4xx는 요청한 쪽, 5xx는 서버 쪽이다.
- 범용 예외 대신 의미가 분명한 전용 예외를 쓰면, 그 상황만 골라서 처리할 수 있다.
- 예외 처리를 한 곳에 모으면 새 API를 추가해도 같은 응답 형식이 유지된다.


## 4. 카드가 있는 카테고리를 삭제하면 500 응답이 나가는 문제

- 날짜: 2026-12-19 (M4 응답 코드 정리 중 발견)

### 문제 / 상황

삭제 응답을 204로 바꾸고 확인하던 중, 카드가 속해 있는 카테고리를 삭제하자 `500 Internal Server Error`가 응답됐다. 카드가 없는 카테고리는 정상적으로 204가 나왔다.

```
DELETE /api/categories/1

HTTP/1.1 500
{
  "status": 500,
  "error": "Internal Server Error",
  "path": "/api/categories/1"
}
```

### 원인

서버 로그에 DB가 삭제를 거부한 기록이 있었다.

```
Cannot delete or update a parent row: a foreign key constraint fails
(`engcard`.`card`, ... FOREIGN KEY (`category_id`) REFERENCES `category` (`id`))

DataIntegrityViolationException: could not execute statement ... [delete from category where id=?]
```

`card.category_id`가 이 카테고리를 참조하고 있어서 외래 키 제약 조건에 걸렸다. DB의 거부가 `DataIntegrityViolationException`으로 올라왔는데, 이를 처리하는 곳이 없어 500이 응답됐다.

데이터는 DB가 지켜 줬지만, 요청한 쪽은 이유를 알 수 없었고 서버 고장으로 보였다.

### 검토한 방법

| 방법 | 판단 |
|---|---|
| 카테고리를 지울 때 카드도 함께 삭제 (cascade) | 요청 한 번에 카드가 전부 사라진다. 되돌릴 수 없어 위험하다. |
| `DataIntegrityViolationException`을 전역에서 처리 | 길이 초과 등 다른 DB 제약 위반에도 발생하는 예외라, 원인을 구분해 안내할 수 없다. |
| 삭제 전에 카드 존재 여부를 확인하고 거절 | 이유를 정확히 알릴 수 있고, DB 오류까지 가지 않는다. **채택** |

상태 코드는 409 Conflict로 정했다. 요청 형식은 올바르지만 현재 데이터 상태와 충돌해서 처리할 수 없는 경우이고, 카드를 옮기거나 지운 뒤에는 같은 요청이 성공하기 때문이다.

### 해결

1. `ConflictException`을 만들고 `GlobalExceptionHandler`에서 409로 응답하게 했다.
2. `CardRepository`에 `existsByCategoryId`를 추가했다.
3. `CategoryService.delete`에서 삭제 전에 확인하도록 했다.

```java
if (cardRepository.existsByCategoryId(id)) {
    throw new ConflictException("카드가 있는 카테고리는 삭제할 수 없습니다. id=" + id);
}
categoryRepository.delete(category);
```

### 결과

| 요청 | 변경 전 | 변경 후 |
|---|---|---|
| 카드가 있는 카테고리 삭제 | 500, 이유 없음 | 409, "카드가 있는 카테고리는 삭제할 수 없습니다. id=1" |
| 카드가 없는 카테고리 삭제 | 204 | 204 (변화 없음) |

변경 후에는 `delete` 쿼리가 실행되지 않는다. DB 오류가 나기 전에 애플리케이션에서 먼저 판단한다.

### 배운 점

- 성공하는 경우만 확인하면 놓친다. 응답 코드를 바꾼 뒤 데이터가 있는 대상으로도 시도해서 발견했다.
- 400은 요청 내용이 잘못된 경우, 409는 요청은 올바르지만 현재 상태와 충돌하는 경우다.
- DB 제약 조건은 마지막 안전장치로 두고, 예상할 수 있는 실패는 애플리케이션에서 먼저 확인해 의도를 가진 예외로 바꿔 주는 편이 낫다.

## 5. 컴파일도 되고 테스트도 통과하는데, 다른 회원의 카드가 조회되는 문제

- 날짜: 2026-12-26 (M7 카드를 회원별로 분리하던 중 발견)

### 문제 / 상황

카드 목록을 "로그인한 회원의 것만" 나오게 바꾸는 중이었다. `CardRepository`에서 회원을 따지지 않는 조회 메서드 두 개(`findAll`, `findByCategoryId`)를 지우고, 회원 조건이 붙은 메서드로 교체했다.

빨간 줄 없이 컴파일됐고 앱도 정상적으로 켜졌다. 그런데 카드를 하나도 만들지 않은 두 번째 회원의 토큰으로 조회하자, 첫 번째 회원의 카드 6장이 그대로 나왔다.

```
GET /api/cards   (두 번째 회원의 토큰)

HTTP/1.1 200
"totalElements": 6      ← 기대한 값은 0
```

### 원인

`CardService.findAll`의 한쪽 분기가 예전 호출 그대로 남아 있었다.

```java
if (categoryId == null) {
    return cardRepository.findAll(pageable);   // 회원 조건 없음
}
```

`CardRepository`에 직접 적었던 `findAll(Pageable)`은 지웠지만, 이 메서드는 원래 `JpaRepository`가 물려주는 것이었다. 내가 적은 것은 `@EntityGraph`를 붙이려고 `@Override`한 것이었으므로, 지워도 부모의 `findAll(Pageable)`은 그대로 남는다. 그래서 호출부는 오류 없이 부모의 메서드로 연결됐고, 그 메서드는 회원을 가리지 않고 전체를 조회한다.

"메서드를 지웠으니 쓰는 곳이 있으면 컴파일 오류가 날 것"이라고 기대했지만, 상속받은 메서드에는 그 기대가 통하지 않았다.

같은 작업 중에 비슷한 종류의 실수가 하나 더 있었다. 컨트롤러에서 삭제를 호출할 때 인자 순서를 뒤바꿔 적었다.

```java
// CardService: delete(Long memberId, Long id)
cardService.delete(id, memberId);   // 순서가 반대
```

두 값이 모두 `Long`이라 컴파일러는 구분하지 못한다. 이 상태에서 `./gradlew test`는 13개 모두 통과했다. 카드 삭제를 확인하는 테스트가 없었기 때문이다. 이 실수는 실행 전에 코드 검토에서 발견했다. 그대로 실행됐다면 "카드 번호가 회원 번호이고, 주인이 카드 번호인 카드"를 찾게 되어, 자기 카드를 삭제해도 404가 나왔을 것이다.

### 검토한 방법

| 방법 | 판단 |
|---|---|
| 코드를 고칠 때 더 주의해서 확인 | 이번에 놓친 것이 바로 그 방식이었다. 컴파일러가 알려 주지 않는 실수는 눈으로만 막기 어렵다. |
| 회원 번호와 카드 번호를 서로 다른 타입으로 만들어 컴파일러가 구분하게 함 | 인자 순서 실수는 막을 수 있지만, 현재 규모에서는 코드 전체를 바꿔야 해 부담이 크다. 상속된 `findAll` 문제는 해결하지 못한다. |
| "다른 회원의 데이터는 보이지 않는다"를 테스트로 확인 | 두 실수 모두 실행 결과가 달라지므로 테스트로 잡을 수 있다. **채택** |

### 해결

1. `CardService.findAll`의 두 분기가 모두 회원 조건이 붙은 메서드를 쓰도록 고쳤다.

```java
if (categoryId == null) {
    return cardRepository.findByMemberId(memberId, pageable);
}
return cardRepository.findByMemberIdAndCategoryId(memberId, categoryId, pageable);
```

2. 컨트롤러의 삭제 호출을 `cardService.delete(memberId, id)`로 바로잡았다.
3. `CardApiTest`에 테스트 세 개를 추가했다.
   - `카드_목록에는_내_카드만_나온다`: 내 카드 1장과 다른 회원의 카드 1장을 넣고, 내 토큰으로 조회하면 1장만 나오는지 확인
   - `남의_카드를_조회하면_404`
   - `내_카드를_삭제하면_204`

### 결과

| 요청 | 변경 전 | 변경 후 |
|---|---|---|
| 두 번째 회원이 카드 목록 조회 | 200, 첫 번째 회원의 카드 6장 | 200, 0장 |
| 첫 번째 회원이 카드 목록 조회 | 200, 6장 | 200, 6장 (변화 없음) |
| 자기 카드 삭제 | (인자 순서가 뒤바뀐 채였다면 404) | 204 |

테스트는 13개에서 16개가 됐다. 목록 테스트는 다른 회원의 카드를 일부러 한 장 넣어 두므로, 회원 조건이 빠지면 2장이 조회되어 실패한다.

### 배운 점

- 컴파일이 되고 기존 테스트가 통과한다는 것은 "있는 검사를 통과했다"는 뜻이지, 버그가 없다는 뜻이 아니다.
- 상속받은 메서드는 내 코드에서 지워도 사라지지 않는다. `JpaRepository`의 `findAll`처럼 조건 없이 전체를 가져오는 메서드는 언제든 호출될 수 있다.
- 타입이 같은 인자가 나란히 있으면 순서가 바뀌어도 컴파일러가 알려 주지 않는다.
- 접근 제한은 "되어야 할 것이 되는가"만이 아니라 "막혀야 할 것이 막히는가"를 확인해야 한다. 이번에는 두 번째 회원으로 조회해 본 것이 문제를 드러냈다.
- 테스트의 준비 단계에 "보이면 안 되는 데이터"를 함께 넣어야, 조건이 빠졌을 때 결과가 달라져 실패한다.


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