package com.stm.dao;

import java.util.List;
import java.util.Map;

/**
 * iBatis-based DAO sample.
 * SQL ID naming follows legacy style to show migration/readability.
 */
public class SettlementDaoIbatis implements SettlementDao {

    private final Object sqlMapClient;

    public SettlementDaoIbatis(Object sqlMapClient) {
        this.sqlMapClient = sqlMapClient;
    }

    @Override
    public void beginTransaction() {
        // Portfolio placeholder:
        // sqlMapClient.startTransaction();
        // sqlMapClient.getCurrentConnection().setAutoCommit(false);
    }

    @Override
    public void commit() {
        // Portfolio placeholder:
        // sqlMapClient.getCurrentConnection().commit();
    }

    @Override
    public void rollback() {
        // Portfolio placeholder:
        // sqlMapClient.getCurrentConnection().rollback();
    }

    @Override
    public void endTransaction() {
        // Portfolio placeholder:
        // sqlMapClient.endTransaction();
    }

    @Override
    public int getSettlementStatus(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public int getAdjustmentStatusByCustomer(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public List<Map<String, Object>> getClosedSettlementStats(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public List<Map<String, Object>> getRealtimeSettlementStats(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public void insertSettlementRecord(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public void insertSettlementCutoffRecord(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public void deleteSettlementRecord(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public void deleteSettlementCutoffRecord(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public void insertAdjustmentRecord(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }

    @Override
    public void deleteAdjustmentRecord(Map<String, Object> params) {
        throw new UnsupportedOperationException("테스트 DAO 연결 생략");
    }
}
