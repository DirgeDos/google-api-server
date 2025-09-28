package com.payment.google.domain;

import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

@Data
public class GooglePurchaseV2 {
    public String kind;
    public PurchaseStateContext purchaseStateContext;
    public TestPurchaseContext testPurchaseContext = new TestPurchaseContext();
    public String orderId;
    public String obfuscatedExternalAccountId;
    public String regionCode;
    public List<ProductLineItem> productLineItem;
    public Timestamp purchaseCompletionTime;
    public String acknowledgementState;

    @Data
    public static class PurchaseStateContext {
        public String purchaseState;
    }

    @Data
    public static class TestPurchaseContext {
        public String fopType;
    }

    @Data
    public static class ProductLineItem {
        public String productId;
        public ProductOfferDetails productOfferDetails;

        @Data
        public static class ProductOfferDetails {
            public String purchaseOptionId;
            public Integer quantity;
            public Integer refundableQuantity;
            public String consumptionState;
        }
    }
}
