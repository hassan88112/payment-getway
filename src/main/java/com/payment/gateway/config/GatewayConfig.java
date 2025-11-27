package com.payment.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "payment.gateway")
@Data
public class GatewayConfig {

    private StripeConfig stripe = new StripeConfig();
    private PaymobConfig paymob = new PaymobConfig();

    @Data
    public static class StripeConfig {
        private String secretKey;
        private String apiUrl;
    }

    @Data
    public static class PaymobConfig {
        private String apiKey;
        private String apiUrl;
        private String integrationId;
        private String iframeId;
    }
}

