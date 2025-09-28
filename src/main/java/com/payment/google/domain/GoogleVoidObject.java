package com.payment.google.domain;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class GoogleVoidObject {
    private String kind;
    private Timestamp purchaseTimeMillis;
    private Timestamp voidedTimeMillis;
    private Integer voidedSource;
    private Integer voidedReason;
    private Integer voidedQuantity;
    private String purchaseToken;
    private String orderId;
}
