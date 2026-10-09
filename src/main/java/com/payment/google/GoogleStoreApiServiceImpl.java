package com.payment.google;

import com.fasterxml.jackson.databind.JsonNode;
import com.payment.google.json.GoogleJson;
import com.payment.google.domain.*;
import com.payment.google.exception.GoogleApiServiceException;
import com.payment.google.properties.GoogleIdentityProperties;
import com.payment.google.properties.GoogleOAuthProperties;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import io.jsonwebtoken.Jwts;


import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public class GoogleStoreApiServiceImpl implements GoogleStoreApiService {

    private final static String OAUTH_TOKEN_URL = "https://oauth2.googleapis.com/token";
    private final static String OAUTH_GRANT_TYPE = "urn:ietf:params:oauth:grant-type:jwt-bearer";
    private final static String OAUTH_SCOPE = "https://www.googleapis.com/auth/androidpublisher";

    private final static String SUBSCRIPTION_URL = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/%s/purchases/subscriptionsv2/tokens/%s";
    private final static String ONE_TIME_PURCHASE_URL = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/%s/purchases/products/%s/tokens/%s";
    private final static String ONE_TIME_PURCHASE_V2_URL = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/%s/purchases/productsv2/tokens/%s";
    private final static String VOID_PURCHASE_URL = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/%s/purchases/voidedpurchases";
    private final static String SUBSCRIPTION_ACKNOWLEDGE_URL = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/%s/purchases/subscriptions/%s/tokens/%s:acknowledge";
    private final static String ONE_TIME_PURCHASE_ACKNOWLEDGE_URL = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/%s/purchases/products/%s/tokens/%s:acknowledge";
    private final static String ONE_TIME_PURCHASE_CONSUME_URL = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications/%s/purchases/products/%s/tokens/%s:consume";


    private final GoogleIdentityProperties googleIdentityProperties;
    private final GoogleOAuthProperties googleOAuthProperties;
    private final RestTemplate restTemplate;

    public GoogleStoreApiServiceImpl(GoogleIdentityProperties googleIdentityProperties, GoogleOAuthProperties googleOAuthProperties, RestTemplate restTemplate) {
        this.googleIdentityProperties = googleIdentityProperties;
        this.googleOAuthProperties = googleOAuthProperties;
        this.restTemplate = restTemplate;
    }


    @Override
    public GoogleIdentity verifyAndParseIdentityToken(String identityToken) {
        if (identityToken == null || identityToken.isEmpty()) {
            throw new GoogleApiServiceException(500200, "传入的谷歌identityToken为空");
        }
        List<String> clients = null;
        try {
            clients = googleIdentityProperties.getClients()
                    .stream()
                    .map(ClientKey::getClient)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new GoogleApiServiceException(500100, "未配置googleIdentityProperties里面的参数");
        }

        if (clients.isEmpty()) {
            throw new GoogleApiServiceException(500100, "未配置googleIdentityProperties里面的参数");
        }

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                .setAudience(clients)
                .build();

        GoogleIdToken idToken = null;
        try {
            idToken = verifier.verify(identityToken);
        } catch (GeneralSecurityException | IOException e) {
            throw new GoogleApiServiceException(500201, "谷歌identityToken校验失败");
        }

        if (idToken == null) {
            throw new GoogleApiServiceException(500202, "谷歌identityToken过期或yml配置的clientId不匹配");
        }


        GoogleIdToken.Payload payload = idToken.getPayload();
        // Print user identifier
        String userId = payload.getSubject();
        String hostedDomain = payload.getHostedDomain();

        // Get profile information from payload
        String email = payload.getEmail();
        boolean emailVerified = Boolean.valueOf(payload.getEmailVerified());
        String name = (String) payload.get("name");
        String pictureUrl = (String) payload.get("picture");
        String locale = (String) payload.get("locale");
        String familyName = (String) payload.get("family_name");
        String givenName = (String) payload.get("given_name");

        // Use or store profile information
        GoogleIdentity googleIdentity = new GoogleIdentity();
        googleIdentity.setIss(payload.getIssuer());
        googleIdentity.setSub(payload.getSubject());
        googleIdentity.setAzp(payload.getAuthorizedParty());
        googleIdentity.setAud(payload.getAudience().toString());
        googleIdentity.setIat(new Timestamp(payload.getIssuedAtTimeSeconds()));
        googleIdentity.setExp(new Timestamp(payload.getExpirationTimeSeconds()));
        googleIdentity.setEmail(email);
        googleIdentity.setEmailVerified(emailVerified);
        googleIdentity.setName(name);
        googleIdentity.setPicture(pictureUrl);
        googleIdentity.setLocale(locale);
        googleIdentity.setFamilyName(familyName);
        googleIdentity.setGivenName(givenName);
        return googleIdentity;

    }

    @Override
    public String googleAccessToken(String packageName) {
        if (googleOAuthProperties == null || googleOAuthProperties.getKeys().isEmpty()) {
            throw new GoogleApiServiceException(500101, "未配置googleOAuthProperties里面的参数");
        }
        GoogleOAuthKey googleOAuthKey = null;
        try {
            googleOAuthKey = googleOAuthProperties.getKeys().stream()
                    .filter(x -> x.getPackageName().equals(packageName))
                    .findFirst()
                    .orElse(null);
        } catch (NullPointerException e) {
            throw new GoogleApiServiceException(500102, "yml中packageName为空");
        }
        if (googleOAuthKey == null) {
            throw new GoogleApiServiceException(500102, "对应包名的OAuth数据未配置或与传入的包名不匹配");
        }
        if (googleOAuthKey.getPrivateKey() == null || googleOAuthKey.getPrivateKey().isEmpty()) {
            throw new GoogleApiServiceException(500102, "yml中privateKey为空");
        }
        if (googleOAuthKey.getClientEmail() == null || googleOAuthKey.getClientEmail().isEmpty()) {
            throw new GoogleApiServiceException(500102, "yml中ClientEmail为空");
        }
        PrivateKey privateKey = null;
        try {
            String privateKeyPEMWithoutHeaders = googleOAuthKey.getPrivateKey()
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replaceAll(System.lineSeparator(), "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\r\n", "")
                    .replaceAll("\n", "").trim();

            // Base64解码
            byte[] encodedPrivateKey = Base64.getDecoder().decode(privateKeyPEMWithoutHeaders);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encodedPrivateKey);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            privateKey = kf.generatePrivate(keySpec);
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }

        // 创建一个负载（payload）的Map，用于存储自定义声明
        Map<String, Object> header = new HashMap<>();
        header.put("typ", "JWT");

        long nowTime = Timestamp.from(Instant.now()).getTime() / 1000;
        long exp = nowTime + 3590;

        Map<String, Object> claims = new HashMap<>();
        claims.put("iss", googleOAuthKey.getClientEmail());
        claims.put("scope", OAUTH_SCOPE);
        claims.put("aud", OAUTH_TOKEN_URL);
        claims.put("exp", exp);
        claims.put("iat", nowTime);

        String jwt = Jwts.builder()
                .header().add(header).and()
                .claims(claims)
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();

        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("grant_type", OAUTH_GRANT_TYPE);
        map.add("assertion", jwt);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);

        try {
            ResponseEntity<String> responseEntity = restTemplate.exchange(OAUTH_TOKEN_URL, HttpMethod.POST, request, String.class);
            if (HttpStatus.OK != responseEntity.getStatusCode()) {
                throw new GoogleApiServiceException(500103, "网络请求谷歌accessToken失败");
            }
            JsonNode accessToken = GoogleJson.readTree(responseEntity.getBody()).get("access_token");
            if (accessToken == null || !accessToken.isTextual() || accessToken.asText().isBlank()) {
                throw new GoogleApiServiceException(500103, "谷歌 access token 响应缺少有效的 access_token");
            }
            return accessToken.asText();
        } catch (RestClientResponseException e) {
            throw new GoogleApiServiceException(e.getStatusCode().value(), "网络请求谷歌accessToken失败,前面为失败状态码, 失败信息: " + e.getResponseBodyAsString());
        } catch (GoogleApiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }
    }

    @Override
    public GoogleSubscription subscriptionDetails(String token, String packageName) {
        if (token == null || token.isEmpty()) {
            throw new GoogleApiServiceException(500301, "传入的token为空");
        }
        if (packageName == null || packageName.isEmpty()) {
            throw new GoogleApiServiceException(500302, "传入的packageName为空");
        }


        String url = String.format(SUBSCRIPTION_URL, packageName, token);

        try {
            HttpHeaders headers = getHeaders(packageName);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (HttpStatus.OK != exchange.getStatusCode() || exchange.getBody() == null) {
                throw new GoogleApiServiceException(404001, "网络请求谷歌订阅订单失败,或返回值为空");
            }
            return GoogleJson.readValue(exchange.getBody(), GoogleSubscription.class);
        } catch (RestClientResponseException e) {
            throw new GoogleApiServiceException(e.getStatusCode().value(), "网络请求谷歌订阅订单失败,前面为失败状态码, 失败信息: " + e.getResponseBodyAsString());
        } catch (GoogleApiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }
    }

    @Override
    public void subscriptionAcknowledge(String packageName, String subscriptionId, String token) {
        if (token == null || token.isEmpty()) {
            throw new GoogleApiServiceException(500301, "传入的token为空");
        }
        if (packageName == null || packageName.isEmpty()) {
            throw new GoogleApiServiceException(500302, "传入的packageName为空");
        }
        if (subscriptionId == null || subscriptionId.isEmpty()) {
            throw new GoogleApiServiceException(500303, "传入的subscriptionId为空");
        }

        String url = String.format(SUBSCRIPTION_ACKNOWLEDGE_URL, packageName, subscriptionId, token);
        try {
            HttpHeaders headers = getHeaders(packageName);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        } catch (RestClientResponseException e) {
            throw new GoogleApiServiceException(e.getStatusCode().value(), "网络请求谷歌订阅确认失败,前面为失败状态码, 失败信息: " + e.getResponseBodyAsString());
        } catch (GoogleApiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }

    }

    @Override
    public GooglePurchase oneTimePurchaseDetails(String token, String productId, String packageName) {
        if (token == null || token.isEmpty()) {
            throw new GoogleApiServiceException(500301, "传入的token为空");
        }
        if (packageName == null || packageName.isEmpty()) {
            throw new GoogleApiServiceException(500302, "传入的packageName为空");
        }
        if (productId == null || productId.isEmpty()) {
            throw new GoogleApiServiceException(500303, "传入的productId为空");
        }
        String url = String.format(ONE_TIME_PURCHASE_URL, packageName, productId, token);

        try {
            HttpHeaders headers = getHeaders(packageName);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (HttpStatus.OK != exchange.getStatusCode() || exchange.getBody() == null) {
                throw new GoogleApiServiceException(404001, "网络请求谷歌一次性购买订单失败,或返回值为空");
            }
            return GoogleJson.readValue(exchange.getBody(), GooglePurchase.class);
        } catch (RestClientResponseException e) {
            throw new GoogleApiServiceException(e.getStatusCode().value(), "网络请求谷歌一次性购买订单失败,前面为失败状态码, 失败信息: " + e.getResponseBodyAsString());
        } catch (GoogleApiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }
    }

    @Override
    public GooglePurchaseV2 oneTimePurchaseDetailsV2(String token, String packageName) {
        if (token == null || token.isEmpty()) {
            throw new GoogleApiServiceException(500301, "传入的token为空");
        }
        if (packageName == null || packageName.isEmpty()) {
            throw new GoogleApiServiceException(500302, "传入的packageName为空");
        }

        String url = String.format(ONE_TIME_PURCHASE_V2_URL, packageName, token);

        try {
            HttpHeaders headers = getHeaders(packageName);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (HttpStatus.OK != exchange.getStatusCode() || exchange.getBody() == null) {
                throw new GoogleApiServiceException(404001, "网络请求谷歌一次性购买订单V2失败,或返回值为空");
            }
            return GoogleJson.readValue(exchange.getBody(), GooglePurchaseV2.class);
        } catch (RestClientResponseException e) {
            throw new GoogleApiServiceException(e.getStatusCode().value(), "网络请求谷歌一次性购买订单V2失败,前面为失败状态码, 失败信息: " + e.getResponseBodyAsString());
        } catch (GoogleApiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }
    }

    @Override
    public void oneTimePurchaseAcknowledge(String packageName, String productId, String token) {
        if (token == null || token.isEmpty()) {
            throw new GoogleApiServiceException(500301, "传入的token为空");
        }
        if (packageName == null || packageName.isEmpty()) {
            throw new GoogleApiServiceException(500302, "传入的packageName为空");
        }
        if (productId == null || productId.isEmpty()) {
            throw new GoogleApiServiceException(500303, "传入的productId为空");
        }

        String url = String.format(ONE_TIME_PURCHASE_ACKNOWLEDGE_URL, packageName, productId, token);
        try {
            HttpHeaders headers = getHeaders(packageName);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        } catch (RestClientResponseException e) {
            throw new GoogleApiServiceException(e.getStatusCode().value(), "网络请求一次性购买确认失败,前面为失败状态码, 失败信息: " + e.getResponseBodyAsString());
        } catch (GoogleApiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }
    }

    @Override
    public void oneTimePurchaseConsume(String packageName, String productId, String token) {
        if (token == null || token.isEmpty()) {
            throw new GoogleApiServiceException(500301, "传入的token为空");
        }
        if (packageName == null || packageName.isEmpty()) {
            throw new GoogleApiServiceException(500302, "传入的packageName为空");
        }
        if (productId == null || productId.isEmpty()) {
            throw new GoogleApiServiceException(500303, "传入的productId为空");
        }

        String url = String.format(ONE_TIME_PURCHASE_CONSUME_URL, packageName, productId, token);
        try {
            HttpHeaders headers = getHeaders(packageName);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        } catch (RestClientResponseException e) {
            throw new GoogleApiServiceException(e.getStatusCode().value(), "网络请求一次性购买消费确认失败,前面为失败状态码, 失败信息: " + e.getResponseBodyAsString());
        } catch (GoogleApiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }
    }


    @Override
    public GoogleVoidObject voidedPurchases(String packageName, String startTime, String endTime) {
        if (packageName == null || packageName.isEmpty()) {
            throw new GoogleApiServiceException(500302, "传入的packageName为空");
        }

        String baseUrl = String.format(VOID_PURCHASE_URL, packageName);
        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(baseUrl);
        if (startTime != null && endTime != null) {
            uriComponentsBuilder
                    .queryParam("startTime", startTime)
                    .queryParam("endTime", endTime);
        }
        uriComponentsBuilder.queryParam("type", "1");
        String url = uriComponentsBuilder.toUriString();

        try {
            HttpHeaders headers = getHeaders(packageName);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> exchange = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (HttpStatus.OK != exchange.getStatusCode() || exchange.getBody() == null) {
                throw new GoogleApiServiceException(404001, "网络请求谷歌退款订单列表失败,或返回值为空");
            }
            return GoogleJson.readValue(exchange.getBody(), GoogleVoidObject.class);
        } catch (RestClientResponseException e) {
            throw new GoogleApiServiceException(e.getStatusCode().value(), "网络请求谷歌退款订单列表失败,前面为失败状态码, 失败信息: " + e.getResponseBodyAsString());
        } catch (GoogleApiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new GoogleApiServiceException(500501, "未知错误,错误信息: " + e.getMessage());
        }
    }



    private HttpHeaders getHeaders(String packageName) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + googleAccessToken(packageName));
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}
