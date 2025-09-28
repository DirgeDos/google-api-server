package com.payment.google.properties;


import com.payment.google.domain.ClientKey;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@EnableConfigurationProperties({GoogleIdentityProperties.class})
@ConfigurationProperties(prefix = "google.identity")
@Data
public class GoogleIdentityProperties {
    private List<ClientKey> clients = new ArrayList<>();
}
