package com.payment.google.autoconfigure;

import com.payment.google.GoogleStoreApiService;
import com.payment.google.GoogleStoreApiServiceImpl;
import com.payment.google.properties.GoogleIdentityProperties;
import com.payment.google.properties.GoogleOAuthProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;


@AutoConfiguration(after = HttpClientAutoConfiguration.class)
@EnableConfigurationProperties({GoogleIdentityProperties.class, GoogleOAuthProperties.class})
@RequiredArgsConstructor
public class GoogleAutoConfiguration {
    private final GoogleIdentityProperties googleIdentityProperties;
    private final GoogleOAuthProperties googleOAuthProperties;

    @Bean
    @ConditionalOnMissingBean(GoogleStoreApiService.class)
    public GoogleStoreApiService defaultGoogleStoreApiService(@Qualifier("googleRestTemplate") RestTemplate restTemplate) {
        return new GoogleStoreApiServiceImpl(this.googleIdentityProperties, this.googleOAuthProperties, restTemplate);
    }
}
