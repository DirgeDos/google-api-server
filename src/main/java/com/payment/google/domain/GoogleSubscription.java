package com.payment.google.domain;

import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

@Data
public class GoogleSubscription {
    private String kind;
    private String regionCode;
    private List<SubscriptionPurchaseLineItem> lineItems;
    private Timestamp startTime;
    private String subscriptionState;
    private String latestOrderId;
    private String linkedPurchaseToken;
    private PausedStateContext pausedStateContext;
    private CanceledStateContext canceledStateContext;
    private TestPurchase testPurchase;
    private String acknowledgementState;
    private ExternalAccountIdentifiers externalAccountIdentifiers;
    private SubscribeWithGoogleInfo subscribeWithGoogleInfo;

    @Data
    public static class SubscriptionPurchaseLineItem {
        private String productId;
        private Timestamp expiryTime;
        private AutoRenewingPlan autoRenewingPlan;
        private PrepaidPlan prepaidPlan;
        private OfferDetails offerDetails;
    }

    @Data
    public static class AutoRenewingPlan{
        private Boolean autoRenewEnabled;
    }

    @Data
    public static class PrepaidPlan{
        private Timestamp allowExtendAfterTime;
    }

    @Data
    public static class OfferDetails{
        private List<String> offerTags;
        private String basePlanId;
        private String offerId;
    }

    @Data
    public static class PausedStateContext {
        private Timestamp autoResumeTime;
    }

    @Data
    public static class ExternalAccountIdentifiers {
        private String externalAccountId;
        private String obfuscatedExternalAccountId;
        private String obfuscatedExternalProfileId;
    }

    @Data
    public static class SubscribeWithGoogleInfo {
        private String profileId;
        private String profileName;
        private String emailAddress;
        private String givenName;
        private String familyName;
    }

    @Data
    public static class CanceledStateContext {
        private UserInitiatedCancellation userInitiatedCancellation;
        private SystemInitiatedCancellation systemInitiatedCancellation;
        private DeveloperInitiatedCancellation developerInitiatedCancellation;
        private ReplacementCancellation replacementCancellation;
    }

    @Data
    public static class UserInitiatedCancellation {
        private CancelSurveyResult cancelSurveyResult;
        private Timestamp cancelTime;
    }

    @Data
    public static class CancelSurveyResult {
        private String reason;
        private String reasonUserInput;
    }

    @Data
    public static class SystemInitiatedCancellation {}
    @Data
    public static class DeveloperInitiatedCancellation {}
    @Data
    public static class ReplacementCancellation {}
    @Data
    public static class TestPurchase {}

}
