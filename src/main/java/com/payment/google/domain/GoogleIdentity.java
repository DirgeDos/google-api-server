package com.payment.google.domain;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class GoogleIdentity {
    private String iss;
    private String sub;
    private String azp;
    private String aud;
    private Timestamp iat;
    private Timestamp exp;

    private String email;
    private Boolean emailVerified;
    private String name;
    private String picture;
    private String givenName;
    private String familyName;
    private String locale;
}
