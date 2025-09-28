package com.payment.google.domain;

import lombok.Data;

@Data
public class GoogleOAuthKey {
    private String packageName;
    private String privateKey;
    private String clientEmail;
}
