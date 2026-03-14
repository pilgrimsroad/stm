package com.stm.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.stm.dao.SettlementDao;
import com.stm.dto.AdjustmentCommand;
import com.stm.dto.SettlementSearchRequest;
import com.stm.model.SettlementPolicy;
import com.stm.model.SettlementType;

public class SettlementServiceImpl implements SettlementService {

    private final SettlementDao settlementDao;

    public SettlementServiceImpl(SettlementDao settlementDao) {
        this.settlementDao = settlementDao;
    }

    @Override
    public SettlementPolicy resolvePolicy(SettlementType type) {
        if (type != SettlementType.CUSTOMER) {
            throw new IllegalArgumentException("Unsupported settlement type: " + type);
        }
        return new SettlementPolicy(10000, "table_customer", "000", "000", "CUSTOMER", false);
    }

    @Override
    public List<Map<String, Object>> searchSettlementStats(SettlementSearchRequest request) throws Exception {
        int status = settlementDao.getSettlementStatus(paramsForStatus(request.getYymm(), request.getType()));
        return status > 0 ? getClosedSettlementStats(request) : getRealtimeSettlementStats(request);
    }

    @Override
    public List<Map<String, Object>> getRealtimeSettlementStats(SettlementSearchRequest request) throws Exception {
        Map<String, Object> params = buildBaseParams(request);
        SettlementPolicy policy = resolvePolicy(request.getType());
        List<Map<String, Object>> rows = settlementDao.getRealtimeSettlementStats(params);
        applySettlementAmounts(rows, policy);
        return rows;
    }

    @Override
    public List<Map<String, Object>> getClosedSettlementStats(SettlementSearchRequest request) throws Exception {
        Map<String, Object> params = buildBaseParams(request);
        SettlementPolicy policy = resolvePolicy(request.getType());
        List<Map<String, Object>> rows = settlementDao.getClosedSettlementStats(params);
        applySettlementAmounts(rows, policy);
        return rows;
    }

    @Override
    public void closeSettlement(SettlementSearchRequest request, String operatorId) throws Exception {
        int status = settlementDao.getSettlementStatus(paramsForStatus(request.getYymm(), request.getType()));
        if (status > 0) {
            throw new IllegalStateException("이미 마감된 데이터입니다. 마감취소 후 다시 시도하세요.");
        }

        Map<String, Object> params = buildBaseParams(request);
        params.put("insertId", operatorId);
        List<Map<String, Object>> realtimeRows = getRealtimeSettlementStats(request);
        enrichSummary(params, realtimeRows);
        try {
            settlementDao.beginTransaction();
            settlementDao.insertSettlementRecord(params);
            settlementDao.insertSettlementCutoffRecord(params);
            settlementDao.commit();
        } catch (Exception e) {
            settlementDao.rollback();
            throw e;
        } finally {
            settlementDao.endTransaction();
        }
    }

    @Override
    public void cancelSettlement(String yymm, SettlementType type, String operatorId) throws Exception {
        int status = settlementDao.getSettlementStatus(paramsForStatus(yymm, type));
        if (status == 0) {
            throw new IllegalStateException("마감 데이터가 없어 취소할 수 없습니다.");
        }

        Map<String, Object> params = new HashMap<>();
        params.put("yymm", yymm);
        params.put("type", type.name());
        params.put("operatorId", operatorId);
        try {
            settlementDao.beginTransaction();
            settlementDao.deleteSettlementRecord(params);
            settlementDao.deleteSettlementCutoffRecord(params);
            settlementDao.commit();
        } catch (Exception e) {
            settlementDao.rollback();
            throw e;
        } finally {
            settlementDao.endTransaction();
        }
    }

    @Override
    public boolean closeOrCancelSettlement(SettlementSearchRequest request, String operatorId) throws Exception {
        int status = settlementDao.getSettlementStatus(paramsForStatus(request.getYymm(), request.getType()));
        if (status == 0) {
            closeSettlement(request, operatorId);
            return true;
        }
        cancelSettlement(request.getYymm(), request.getType(), operatorId);
        return false;
    }

    @Override
    public void createAdjustment(AdjustmentCommand command) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("yymm", command.getYymm());
        params.put("type", command.getType().name());
        params.put("customer_id", command.getCustomerId());
        params.put("adQty", command.getAdjustQty());
        params.put("adAmt", command.getAdjustAmount());
        params.put("adjustDeliv", command.getAdjustDelivery());
        params.put("loginId", command.getOperatorId());
        params.put("description",
                "조정내역- [기준월: " + command.getYymm()
                        + ", 항목: " + command.getType().name()
                        + ", 고객ID: " + command.getCustomerId() + "]");
        try {
            settlementDao.beginTransaction();
            settlementDao.insertAdjustmentRecord(params);
            settlementDao.commit();
        } catch (Exception e) {
            settlementDao.rollback();
            throw e;
        } finally {
            settlementDao.endTransaction();
        }
    }

    @Override
    public void deleteAdjustment(String yymm, SettlementType type, String customerId, String operatorId) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("yymm", yymm);
        params.put("type", type.name());
        params.put("customer_id", customerId);
        params.put("loginId", operatorId);
        try {
            settlementDao.beginTransaction();
            settlementDao.deleteAdjustmentRecord(params);
            settlementDao.commit();
        } catch (Exception e) {
            settlementDao.rollback();
            throw e;
        } finally {
            settlementDao.endTransaction();
        }
    }

    @Override
    public int getSettlementStatus(String yymm, SettlementType type) throws Exception {
        return settlementDao.getSettlementStatus(paramsForStatus(yymm, type));
    }

    @Override
    public int getAdjustmentStatusByCustomer(String yymm, SettlementType type, String customerId) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("yymm", yymm);
        params.put("type", type.name());
        params.put("customer_id", customerId);
        return settlementDao.getAdjustmentStatusByCustomer(params);
    }

    private Map<String, Object> buildBaseParams(SettlementSearchRequest request) {
        SettlementPolicy policy = resolvePolicy(request.getType());
        Map<String, Object> params = new HashMap<>();
        params.put("yymm", request.getYymm());
        params.put("type", request.getType().name());
        params.put("paramfromDate", normalizeDate(request.getFromDate()));
        params.put("paramtoDate", normalizeDate(request.getToDate()));
        params.put("standard_amt", policy.getStandardAmount());
        params.put("standard_delivery_amt", policy.getDeliveryAmount());
        params.put("referenceTable", policy.getReferenceTable());
        params.put("readtypecd_mng", policy.getReadTypeMng());
        params.put("readtypecd_nor", policy.getReadTypeNor());
        params.put("code1", policy.getChannelCode());
        params.put("service", policy.isServiceFlag() ? "service" : "");
        params.put("code2", policy.isServiceFlag() ? "999" : "");
        return params;
    }

    private Map<String, Object> paramsForStatus(String yymm, SettlementType type) {
        Map<String, Object> params = new HashMap<>();
        params.put("yymm", yymm);
        params.put("type", type.name());
        return params;
    }

    private String normalizeDate(String value) {
        return value == null ? null : value.replace("-", "");
    }

    /**
     * 정산금 계산 로직:
     * - settlement_amt = qty * standardAmount
     * - delivery_amt   = qty * deliveryAmount
     * 
     * amount 컬럼이 있는 경우 확인 편의를 위해 원본 금액도 함께 유지한다.
     */
    private void applySettlementAmounts(List<Map<String, Object>> rows, SettlementPolicy policy) {
        for (Map<String, Object> row : rows) {
            int qty = toInt(row.get("qty"));
            int baseAmount = row.containsKey("amount")
                    ? toInt(row.get("amount"))
                    : qty * policy.getStandardAmount();

            int settlementAmt = qty > 0 ? qty * policy.getStandardAmount() : baseAmount;
            int deliveryAmt = qty > 0 ? qty * policy.getDeliveryAmount() : 0;

            row.put("standard_amt", policy.getStandardAmount());
            row.put("standard_delivery_amt", policy.getDeliveryAmount());
            row.put("settlement_amt", settlementAmt);
            row.put("delivery_amt", deliveryAmt);
        }
    }

    private int toInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void enrichSummary(Map<String, Object> params, List<Map<String, Object>> rows) {
        int totalSettlementAmt = 0;
        int totalDeliveryAmt = 0;
        int totalQty = 0;
        for (Map<String, Object> row : rows) {
            totalSettlementAmt += toInt(row.get("settlement_amt"));
            totalDeliveryAmt += toInt(row.get("delivery_amt"));
            totalQty += toInt(row.get("qty"));
        }
        params.put("total_settlement_amt", totalSettlementAmt);
        params.put("total_delivery_amt", totalDeliveryAmt);
        params.put("total_qty", totalQty);
        params.put("row_count", rows.size());
    }
}
