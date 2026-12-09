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