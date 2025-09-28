package com.payment.google.autoconfigure;

import com.payment.google.GoogleStoreApiService;
import com.payment.google.GoogleStoreApiServiceImpl;
import com.payment.google.properties.GoogleIdentityProperties;
import com.payment.google.properties.GoogleOAuthProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;


@Configuration
@EnableConfigurationProperties({GoogleIdentityProperties.class, GoogleOAuthProperties.class})
@RequiredArgsConstructor
@AutoConfigureAfter({HttpClientAutoConfiguration.class})
public class GoogleAutoConfiguration {
    private final GoogleIdentityProperties googleIdentityProperties;
    private final GoogleOAuthProperties googleOAuthProperties;

    @Bean
    public GoogleStoreApiService defaultGoogleStoreApiService(RestTemplate restTemplate) {
        return new GoogleStoreApiServiceImpl(this.googleIdentityProperties, this.googleOAuthProperties, restTemplate);
    }
}
