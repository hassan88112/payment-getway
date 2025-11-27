package com.payment.gateway.gateway;

import com.payment.gateway.model.Country;
import com.payment.gateway.model.enums.PaymentGatewayType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GatewayFactory {

    private final StripeGatewayService stripeGatewayService;
    private final PaymobGatewayService paymobGatewayService;

    public GatewayFactory(StripeGatewayService stripeGatewayService, PaymobGatewayService paymobGatewayService) {
        this.stripeGatewayService = stripeGatewayService;
        this.paymobGatewayService = paymobGatewayService;
    }

    public PaymentGateway getGateway(Country country) {
        log.info("Selecting payment gateway for country: {} ({})", country.getName(), country.getGateway());
        
        if (country.getGateway() == PaymentGatewayType.PAYMOB) {
            return paymobGatewayService;
        } else {
            return stripeGatewayService;
        }
    }

    public PaymentGateway getGateway(PaymentGatewayType gatewayType) {
        log.info("Selecting payment gateway: {}", gatewayType);
        
        if (gatewayType == PaymentGatewayType.PAYMOB) {
            return paymobGatewayService;
        } else {
            return stripeGatewayService;
        }
    }
}

