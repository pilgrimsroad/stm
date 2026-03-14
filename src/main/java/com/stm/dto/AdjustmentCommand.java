package com.stm.dto;

import com.stm.model.SettlementType;

public class AdjustmentCommand {
    private String yymm;
    private SettlementType type;
    private String customerId;
    private int adjustQty;
    private int adjustAmount;
    private int adjustDelivery;
    private String operatorId;

    public String getYymm() {
        return yymm;
    }

    public void setYymm(String yymm) {
        this.yymm = yymm;
    }

    public SettlementType getType() {
        return type;
    }

    public void setType(SettlementType type) {
        this.type = type;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public int getAdjustQty() {
        return adjustQty;
    }

    public void setAdjustQty(int adjustQty) {
        this.adjustQty = adjustQty;
    }

    public int getAdjustAmount() {
        return adjustAmount;
    }

    public void setAdjustAmount(int adjustAmount) {
        this.adjustAmount = adjustAmount;
    }

    public int getAdjustDelivery() {
        return adjustDelivery;
    }

    public void setAdjustDelivery(int adjustDelivery) {
        this.adjustDelivery = adjustDelivery;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }
}
