package com.payment.google.autoconfigure;

import com.payment.google.GoogleStoreApiService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class GoogleAutoConfigurationTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(HttpClientAutoConfiguration.class, GoogleAutoConfiguration.class));

    @Test
    void createsServiceAlongsideHostHttpBeans() {
        runner.withBean("restTemplate", RestTemplate.class, RestTemplate::new)
                .withBean("clientHttpRequestFactory", org.springframework.http.client.ClientHttpRequestFactory.class,
                        org.springframework.http.client.SimpleClientHttpRequestFactory::new)
                .withPropertyValues("google.http.connect-timeout=2s", "google.http.read-timeout=3s")
                .run(context -> {
                    assertThat(context).hasNotFailed().hasSingleBean(GoogleStoreApiService.class);
                    assertThat(context).hasBean("googleRestTemplate").hasBean("restTemplate");
                    assertThat(context.getBean(com.payment.google.properties.HttpClientProperties.class)
                            .getConnectTimeout()).isEqualTo(java.time.Duration.ofSeconds(2));
                });
    }

    @Test
    void respectsCustomServiceAndGoogleHttpClient() {
        GoogleStoreApiService customService = mock(GoogleStoreApiService.class);
        RestTemplate customHttpClient = new RestTemplate();
        runner.withBean("customService", GoogleStoreApiService.class, () -> customService)
                .withBean("googleRestTemplate", RestTemplate.class, () -> customHttpClient)
                .run(context -> {
                    assertThat(context).hasNotFailed().hasSingleBean(GoogleStoreApiService.class);
                    assertThat(context.getBean(GoogleStoreApiService.class)).isSameAs(customService);
                    assertThat(context.getBean("googleRestTemplate")).isSameAs(customHttpClient);
                });
    }

    @Test
    void publishesAutoConfigurationImports() {
        assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
                .contains(HttpClientAutoConfiguration.class.getName(), GoogleAutoConfiguration.class.getName());
    }
}
