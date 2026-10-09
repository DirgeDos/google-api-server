package com.payment.google;

import com.payment.google.domain.GoogleOAuthKey;
import com.payment.google.exception.GoogleApiServiceException;
import com.payment.google.properties.GoogleIdentityProperties;
import com.payment.google.properties.GoogleOAuthProperties;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GoogleStoreApiServiceImplTest {
    @Test
    void signsRsaAssertionAndParsesJacksonTokenResponse() throws Exception {
        KeyPair keyPair = createKeyPair();
        RestTemplate http = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(http).build();
        server.expect(requestTo("https://oauth2.googleapis.com/token"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("assertion=")))
                .andExpect(request -> {
                    var output = (org.springframework.mock.http.client.MockClientHttpRequest) request;
                    String form = output.getBodyAsString();
                    String assertion = java.util.Arrays.stream(form.split("&"))
                            .filter(part -> part.startsWith("assertion="))
                            .map(part -> URLDecoder.decode(part.substring("assertion=".length()), StandardCharsets.UTF_8))
                            .findFirst().orElseThrow();
                    var claims = Jwts.parser().verifyWith((RSAPublicKey) keyPair.getPublic()).build()
                            .parseSignedClaims(assertion).getPayload();
                    assertThat(claims.getIssuer()).isEqualTo("service@example.com");
                    assertThat(claims.get("scope", String.class))
                            .isEqualTo("https://www.googleapis.com/auth/androidpublisher");
                    assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
                })
                .andRespond(withSuccess("{\"access_token\":\"token-value\",\"expires_in\":3600}", MediaType.APPLICATION_JSON));
        assertThat(createService(keyPair, http).googleAccessToken("example.app")).isEqualTo("token-value");
        server.verify();
    }

    @Test
    void rejectsMissingAccessToken() throws Exception {
        RestTemplate http = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(http).build();
        server.expect(requestTo("https://oauth2.googleapis.com/token"))
                .andRespond(withSuccess("{\"expires_in\":3600}", MediaType.APPLICATION_JSON));
        GoogleStoreApiServiceImpl service = createService(createKeyPair(), http);
        assertThatThrownBy(() -> service.googleAccessToken("example.app"))
                .isInstanceOf(GoogleApiServiceException.class)
                .hasMessageContaining("access_token");
        server.verify();
    }

    private KeyPair createKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private GoogleStoreApiServiceImpl createService(KeyPair keyPair, RestTemplate http) {
        GoogleOAuthKey key = new GoogleOAuthKey();
        key.setPackageName("example.app");
        key.setClientEmail("service@example.com");
        key.setPrivateKey("-----BEGIN PRIVATE KEY-----\n"
                + Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----");
        GoogleOAuthProperties oauth = new GoogleOAuthProperties();
        oauth.setKeys(List.of(key));
        return new GoogleStoreApiServiceImpl(new GoogleIdentityProperties(), oauth, http);
    }
}
