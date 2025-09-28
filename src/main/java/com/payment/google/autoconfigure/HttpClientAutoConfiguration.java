

package com.payment.google.autoconfigure;

import com.payment.google.properties.HttpClientProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;


@Configuration
@ConditionalOnMissingBean(name = {"rest-template"})
@RequiredArgsConstructor
@EnableConfigurationProperties({HttpClientProperties.class})
public class HttpClientAutoConfiguration {

    @Bean(name = "rest-template")
    public RestTemplate restTemplate(ClientHttpRequestFactory clientHttpRequestFactory) {
        return new RestTemplate(clientHttpRequestFactory);
    }

    @Bean(name = {"clientHttpRequestFactory"})
    public ClientHttpRequestFactory clientHttpRequestFactory(HttpClientProperties httpClientProperties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) httpClientProperties.getConnectTimeout().toMillis());
        factory.setReadTimeout((int) httpClientProperties.getReadTimeout().toMillis());
        return factory;
    }
}
