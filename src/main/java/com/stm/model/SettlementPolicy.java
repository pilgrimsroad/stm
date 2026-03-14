package com.stm.model;

public class SettlementPolicy {
    private final int standardAmount;
    private final String referenceTable;
    private final String readTypeMng;
    private final String readTypeNor;
    private final String channelCode;
    private final boolean serviceFlag;

    public SettlementPolicy(
            int standardAmount,
            String referenceTable,
            String readTypeMng,
            String readTypeNor,
            String channelCode,
            boolean serviceFlag
    ) {
        this.standardAmount = standardAmount;
        this.referenceTable = referenceTable;
        this.readTypeMng = readTypeMng;
        this.readTypeNor = readTypeNor;
        this.channelCode = channelCode;
        this.serviceFlag = serviceFlag;
    }

    public int getStandardAmount() {
        return standardAmount;
    }

    public int getDeliveryAmount() {
        return (int) (standardAmount * 0.75);
    }

    public String getReferenceTable() {
        return referenceTable;
    }

    public String getReadTypeMng() {
        return readTypeMng;
    }

    public String getReadTypeNor() {
        return readTypeNor;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public boolean isServiceFlag() {
        return serviceFlag;
    }
}
