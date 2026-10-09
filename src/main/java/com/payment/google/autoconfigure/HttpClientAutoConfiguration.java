

package com.payment.google.autoconfigure;

import com.payment.google.properties.HttpClientProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;


@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties({HttpClientProperties.class})
public class HttpClientAutoConfiguration {

    @Bean(name = "googleRestTemplate")
    @ConditionalOnMissingBean(name = "googleRestTemplate")
    public RestTemplate restTemplate(@Qualifier("googleClientHttpRequestFactory") ClientHttpRequestFactory clientHttpRequestFactory) {
        return new RestTemplate(clientHttpRequestFactory);
    }

    @Bean(name = "googleClientHttpRequestFactory")
    @ConditionalOnMissingBean(name = "googleClientHttpRequestFactory")
    public ClientHttpRequestFactory clientHttpRequestFactory(HttpClientProperties httpClientProperties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) httpClientProperties.getConnectTimeout().toMillis());
        factory.setReadTimeout((int) httpClientProperties.getReadTimeout().toMillis());
        return factory;
    }
}
