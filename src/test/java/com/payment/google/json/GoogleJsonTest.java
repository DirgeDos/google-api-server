package com.payment.google.json;

import com.payment.google.domain.GooglePurchase;
import com.payment.google.domain.GooglePurchaseV2;
import com.payment.google.domain.GoogleSubscription;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GoogleJsonTest {
    @Test
    void parsesStringMillisecondsAndIgnoresAdditionalFields() throws IOException {
        GooglePurchase purchase = GoogleJson.readValue("""
                {"purchaseTimeMillis":"1728000000123","purchaseState":0,"quantity":2,"newField":true}
                """, GooglePurchase.class);
        assertThat(purchase.getPurchaseTimeMillis().getTime()).isEqualTo(1728000000123L);
        assertThat(purchase.getPurchaseState()).isZero();
        assertThat(purchase.getQuantity()).isEqualTo(2);
    }

    @Test
    void parsesRfc3339WithNanosecondsAndNestedSubscription() throws IOException {
        GoogleSubscription subscription = GoogleJson.readValue("""
                {"startTime":"2026-10-08T08:00:00.123456789Z","lineItems":[
                  {"productId":"monthly","expiryTime":"2026-11-08T16:00:00+08:00",
                   "autoRenewingPlan":{"autoRenewEnabled":true,"newField":1}}]}
                """, GoogleSubscription.class);
        assertThat(subscription.getStartTime().toInstant())
                .isEqualTo(Instant.parse("2026-10-08T08:00:00.123456789Z"));
        assertThat(subscription.getLineItems()).hasSize(1);
        assertThat(subscription.getLineItems().getFirst().getExpiryTime().toInstant())
                .isEqualTo(Instant.parse("2026-11-08T08:00:00Z"));
        assertThat(subscription.getLineItems().getFirst().getAutoRenewingPlan().getAutoRenewEnabled()).isTrue();
    }

    @Test
    void parsesV2PublicFieldsAndNullableTimes() throws IOException {
        GooglePurchaseV2 purchase = GoogleJson.readValue("""
                {"purchaseCompletionTime":null,"purchaseStateContext":{"purchaseState":"PURCHASED"},
                 "productLineItem":[{"productId":"coins","productOfferDetails":{"quantity":3}}]}
                """, GooglePurchaseV2.class);
        assertThat(purchase.getPurchaseCompletionTime()).isNull();
        assertThat(purchase.getPurchaseStateContext().getPurchaseState()).isEqualTo("PURCHASED");
        assertThat(purchase.getProductLineItem().getFirst().getProductOfferDetails().getQuantity()).isEqualTo(3);
    }

    @Test
    void rejectsInvalidTimestamps() {
        assertThatThrownBy(() -> GoogleJson.readValue(
                "{\"purchaseTimeMillis\":\"invalid\"}", GooglePurchase.class))
                .isInstanceOf(IOException.class);
    }
}
