# Legacy-to-Portfolio Method Mapping

아래는 레거시 정산 컨트롤러의 핵심 메서드를 경력기술서 항목과 매핑한 표입니다.

| 경력기술서 항목 | 레거시 핵심 메서드(원본) | 포트폴리오 샘플 반영 |
|---|---|---|
| 정산 마감 트랜잭션 처리 | `getCostSettlementCutOff` | `closeSettlement` |
| 납부방식별 정산 분기 | `getCostSettlementCutOff` 내부 `switch(type)` | `resolveTypePolicy` |
| Closed vs Realtime 분기 조회 | `processCostSettlementStats`, `srchCostSettlementStats` | `resolveQueryPath` + 구조문서 |
| 조정(Adjustment) 이력 관리 | `createAdjustmentRecord`, `deleteAdjustmentRecord` | `createAdjustment` |
| ERP 엑셀 자동 생성 | `genExcelCostSettlementStats` | 구조문서의 Excel flow 섹션 |
| 정산 상태 검증 API | `getSettlementStatusByType`, `getSettlementStatusByPeriod`, `getAdjustmentStatusByAgency`, `getCheckAgencyValidity` | `customer_id` 기준 검증 흐름으로 재구성 |

> 목적: 원본 의존성 없이도 핵심 설계/로직의 이해와 설명이 가능하도록 재구성.
