# STM (Settlement Test Module)

월간 구독료 정산 마감 기능의 핵심 로직 기록을 위한 프로젝트입니다.
이 프로젝트는 서버 구동을 위함이 아닌 일부 모듈의 기능 기록 및 테스트가 목적입니다.

## 프로젝트 범위
- 실시간 정산 조회
- 마감 정산 조회
- 미마감 시 마감 처리
- 마감 상태 시 마감취소
- 조정 이력 및 상태 검증 API

## 프로젝트 기술  
- Java 8
- Spring Framework 3.2 (legacy MVC style)
- iBatis 2.3 (SqlMapClient 수동 트랜잭션)
- Oracle 11g

## 세부내역

1) 정산 마감 트랜잭션 처리  
- `startTransaction` / `commit` / `rollback` 수동 제어
- 마감 레코드 + 마감 이력 로그를 원자적으로 처리

2) 납부방식별 정산 로직 분기  
- CUSTOMER 단일 유형
- 정산 기준 금액 `10000`, 기준 테이블 `table_customer` 정책 적용

3) Closed vs Realtime 분기 조회  
- 마감 여부 확인 후 확정 데이터/실시간 데이터 분기

4) 마감/마감취소 토글 처리
- 미마감 상태: 마감 처리
- 마감 상태: 마감취소 처리

5) Adjustment(조정) 이력 관리  
- 조정 등록/삭제 API + `customer_id` 기반 변경 이력 추적


## 참고

- 실제 원본은 레거시 시스템 의존성이 많아 단독 실행이 어렵습니다.
- 본 모듈은 코드 스타일/구조/정책을 전달하기 위한 포트폴리오 요약본입니다.

## JUnit 기능 테스트 (H2)

서버 실행 없이 H2 인메모리 DB로 핵심 로직 테스트가 가능합니다.

사전 조건:
- Java 17+
- Gradle 설치 또는 Gradle Wrapper 사용 가능 환경

- 스키마: `src/test/resources/schema-h2.sql`
- 더미데이터: `src/test/resources/data-h2.sql`
- 테스트 클래스: `src/test/java/com/stm/service/SettlementServiceH2Test.java`

실행 방법:

```bash
cd stm
./gradlew test
```

Wrapper가 없거나 실행 권한 이슈가 있으면:

```bash
cd stm
gradle test
```

포함된 테스트:
- 미마감 타입 조회 시 realtime 경로 사용
- 마감 타입 조회 시 closed 경로 사용
- 마감 처리 시 snapshot + cutoff history 동시 반영
- 마감 상태에서 재마감 차단 검증
- 미마감 상태에서 마감취소 차단 검증
- close/cancel 토글 동작 검증
- 조정 등록/삭제 및 상태 조회 검증

테스트 리포트 확인:
- `build/reports/tests/test/index.html`
