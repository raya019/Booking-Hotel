package com.hotelbooking.common;

import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.hotelbooking.common.config.MidtransProperties;
import com.midtrans.Config;
import com.midtrans.ConfigFactory;
import com.midtrans.httpclient.error.MidtransError;
import com.midtrans.service.MidtransSnapApi;

@Component
public class PaymentGateway {

    private final ConfigFactory paymentIntegrationApi;

    public PaymentGateway(MidtransProperties midtransProperties) {
        Config config = Config.builder()
                .setServerKey(midtransProperties.serverKey())
                .setClientKey(midtransProperties.clientKey())
                .setIsProduction(midtransProperties.isProduction())
                .build();

        this.paymentIntegrationApi = new ConfigFactory(config);
    }

    public MidtransSnapApi payment() {
        return paymentIntegrationApi.getSnapApi();
    }

    public JSONObject checkTransaction(String id) {
        try {
            return paymentIntegrationApi.getCoreApi().checkTransaction(id);
        }
        catch (MidtransError e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMessage());
        }
    }

    public void cancelTransaction(String orderId) {
        try {
            paymentIntegrationApi.getCoreApi().cancelTransaction(orderId);
        }
        catch (MidtransError e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMessage());
        }
    }

    public void refundTransaction(String orderId) {
        try {
            paymentIntegrationApi.getCoreApi().refundTransaction(orderId,
                    java.util.Collections.emptyMap());
        }
        catch (MidtransError e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMessage());
        }
    }
}
