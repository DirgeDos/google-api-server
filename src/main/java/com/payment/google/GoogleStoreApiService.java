package com.payment.google;


import com.payment.google.domain.*;

public interface GoogleStoreApiService {

    GoogleIdentity verifyAndParseIdentityToken(String identityToken);

    String googleAccessToken(String packageName);

    GoogleSubscription subscriptionDetails(String token, String packageName);

    void subscriptionAcknowledge(String packageName, String subscriptionId, String token);

    GooglePurchase oneTimePurchaseDetails(String token, String productId, String packageName);

    GooglePurchaseV2 oneTimePurchaseDetailsV2(String token, String packageName);

    void oneTimePurchaseAcknowledge(String packageName, String productId, String token);

    void oneTimePurchaseConsume(String packageName, String productId, String token);

    GoogleVoidObject voidedPurchases(String packageName, String startTime, String endTime);

}
