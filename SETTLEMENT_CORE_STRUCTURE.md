# Settlement Core Structure

## 1) 정산 조회 흐름 (Closed vs Realtime)

```text
Request(yymm, type, period)
  -> validate type
  -> build policy by type (table/code/standard amount)
  -> check settlement status
      -> closed: select closed stats
      -> open:   select realtime stats
  -> return stats + year list + flag(CLOSE/REALTIME)
```

핵심 포인트:
- 마감 상태가 조회 경로를 결정
- 조회와 정책 매핑을 분리해 유지보수 비용 절감

## 2) 마감 처리 흐름 (Transaction Boundary)

```text
startTransaction
  -> build params(yymm, type, period, operator)
  -> apply type policy
  -> insert settlement record
  -> insert cutoff history record
commit
on error -> rollback
finally  -> endTransaction
```

핵심 포인트:
- 마감 데이터 + 로그가 함께 커밋되어야 함
- 실패 시 전체 롤백으로 데이터 무결성 유지

## 3) 조정(Adjustment) 처리 흐름

```text
startTransaction
  -> validate agency/type/yymm
  -> insert or delete adjustment
  -> write description/audit fields
commit
on error -> rollback
```

핵심 포인트:
- 조정 행위 자체를 이력화해 추적 가능성 확보
- 타입별 리다이렉트/후속 조회 URI를 정책화

## 4) 엑셀 생성 흐름 (ERP Upload Format)

```text
request(type, period)
  -> map type policy
  -> determine closed/realtime query
  -> load excel metadata(style, headers)
  -> query rows
  -> generate workbook(JXL)
  -> return file download
```

핵심 포인트:
- 유형별 정책 + 데이터 추출 + 포맷 생성 단계를 분리
- ERP 업로드 규격에 맞는 반복 가능한 산출물 제공

## 5) 타입 정책 매핑 테이블 (요약)

| Type | Standard | Reference Table |
|---|---:|---|
| CUSTOMER | 10000 | table_customer |

> 실제 운영코드에서는 table/code/read-type/channel 정책이 함께 매핑됨.
