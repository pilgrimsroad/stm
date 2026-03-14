package com.stm.dao;

import java.util.List;
import java.util.Map;

public interface SettlementDao {
    void beginTransaction() throws Exception;
    void commit() throws Exception;
    void rollback() throws Exception;
    void endTransaction() throws Exception;

    int getSettlementStatus(Map<String, Object> params) throws Exception;
    int getAdjustmentStatusByCustomer(Map<String, Object> params) throws Exception;

    List<Map<String, Object>> getClosedSettlementStats(Map<String, Object> params) throws Exception;
    List<Map<String, Object>> getRealtimeSettlementStats(Map<String, Object> params) throws Exception;

    void insertSettlementRecord(Map<String, Object> params) throws Exception;
    void insertSettlementCutoffRecord(Map<String, Object> params) throws Exception;
    void deleteSettlementRecord(Map<String, Object> params) throws Exception;
    void deleteSettlementCutoffRecord(Map<String, Object> params) throws Exception;
    void insertAdjustmentRecord(Map<String, Object> params) throws Exception;
    void deleteAdjustmentRecord(Map<String, Object> params) throws Exception;
}
