package com.payment.google.properties;


import com.payment.google.domain.GoogleOAuthKey;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@EnableConfigurationProperties({GoogleOAuthProperties.class})
@ConfigurationProperties(prefix = "google.oauth")
@Data
public class GoogleOAuthProperties {
    private List<GoogleOAuthKey> keys  = new ArrayList<>();
}
