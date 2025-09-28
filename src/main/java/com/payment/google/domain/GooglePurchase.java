package com.payment.google.domain;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class GooglePurchase {
    private String kind;
    private Timestamp purchaseTimeMillis;       //毫秒数
    private Integer purchaseState;              //订单的购买状态。可能的值包括：0。已购买 1.已取消 2.待处理
    private Integer consumptionState;           //应用内商品的使用状态。可能的值包括：0。还将被消耗 1.已使用
    private String developerPayload;            //开发者指定的字符串，其中包含有关订单的补充信息。
    private String orderId;                     //与应用内商品的购买相关联的订单 ID。
    private Integer purchaseType;               //应用内商品的购买类型。仅当此次购买并非通过标准应用内购买结算流程进行时，才会设置此字段。可能的值包括：0。测试（即通过许可测试账号购买）1.促销（即使用促销代码购买）。不包括 Play Points 购买交易。2. 激励广告（即通过观看视频广告而不是付费观看）
    private Integer acknowledgementState;       //应用内商品的确认状态。可能的值包括：0。尚未确认 1.已确认
    private String purchaseToken;
    private String productId;
    private Integer quantity;
    private String obfuscatedExternalAccountId;
    private String obfuscatedExternalProfileId;
    private String regionCode;
    private Integer refundableQuantity;         //符合退款条件的数量，即尚未退款的数量。该值反映的是基于数量的部分退款和全额退款。
}
