package com.stm.service;

import java.util.List;
import java.util.Map;
import com.stm.dto.AdjustmentCommand;
import com.stm.dto.SettlementSearchRequest;
import com.stm.model.SettlementPolicy;
import com.stm.model.SettlementType;

public interface SettlementService {
    SettlementPolicy resolvePolicy(SettlementType type);
    List<Map<String, Object>> getRealtimeSettlementStats(SettlementSearchRequest request) throws Exception;
    List<Map<String, Object>> getClosedSettlementStats(SettlementSearchRequest request) throws Exception;
    List<Map<String, Object>> searchSettlementStats(SettlementSearchRequest request) throws Exception;
    void closeSettlement(SettlementSearchRequest request, String operatorId) throws Exception;
    void cancelSettlement(String yymm, SettlementType type, String operatorId) throws Exception;
    boolean closeOrCancelSettlement(SettlementSearchRequest request, String operatorId) throws Exception;
    void createAdjustment(AdjustmentCommand command) throws Exception;
    void deleteAdjustment(String yymm, SettlementType type, String customerId, String operatorId) throws Exception;
    int getSettlementStatus(String yymm, SettlementType type) throws Exception;
    int getAdjustmentStatusByCustomer(String yymm, SettlementType type, String customerId) throws Exception;
}
