package com.payment.paypal.service;

import com.paypal.sdk.PaypalServerSdkClient;
import com.paypal.sdk.exceptions.ApiException;
import com.paypal.sdk.http.response.ApiResponse;
import com.paypal.sdk.models.AmountWithBreakdown;
import com.paypal.sdk.models.CaptureOrderInput;
import com.paypal.sdk.models.CheckoutPaymentIntent;
import com.paypal.sdk.models.CreateOrderInput;
import com.paypal.sdk.models.Order;
import com.paypal.sdk.models.OrderApplicationContext;
import com.paypal.sdk.models.OrderApplicationContextShippingPreference;
import com.paypal.sdk.models.OrderApplicationContextUserAction;
import com.paypal.sdk.models.OrderCaptureRequest;
import com.paypal.sdk.models.OrderRequest;
import com.paypal.sdk.models.PurchaseUnitRequest;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaypalService {

    private final PaypalServerSdkClient paypalClient;

    public Order createOrder(
            Double total,
            String currency,
            String method,
            String intent,
            String description,
            String cancelUrl,
            String successUrl
    ) throws ApiException, IOException {

        AmountWithBreakdown amount = new AmountWithBreakdown();
        amount.setCurrencyCode(currency);
        amount.setValue(String.format(Locale.forLanguageTag(currency), "%.2f", total));

        PurchaseUnitRequest purchaseUnit = new PurchaseUnitRequest();
        purchaseUnit.setAmount(amount);
        purchaseUnit.setDescription(description);
        purchaseUnit.setCustomId(method);

        OrderApplicationContext applicationContext = new OrderApplicationContext();
        applicationContext.setCancelUrl(cancelUrl);
        applicationContext.setReturnUrl(successUrl);
        applicationContext.setShippingPreference(OrderApplicationContextShippingPreference.NO_SHIPPING);
        applicationContext.setUserAction(OrderApplicationContextUserAction.PAY_NOW);

        CheckoutPaymentIntent paymentIntent;
        try {
            paymentIntent = CheckoutPaymentIntent.valueOf(intent.toUpperCase());
        } catch (IllegalArgumentException e) {
            paymentIntent = CheckoutPaymentIntent.CAPTURE;
        }

        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setIntent(paymentIntent);
        orderRequest.setPurchaseUnits(List.of(purchaseUnit));
        orderRequest.setApplicationContext(applicationContext);

        CreateOrderInput input = new CreateOrderInput();
        input.setBody(orderRequest);

        ApiResponse<Order> response = paypalClient.getOrdersController().createOrder(input);
        return response.getResult();
    }

    public Order captureOrder(String orderId) throws ApiException, IOException {
        CaptureOrderInput input = new CaptureOrderInput();
        input.setId(orderId);
        input.setBody(new OrderCaptureRequest());

        ApiResponse<Order> response = paypalClient.getOrdersController().captureOrder(input);
        return response.getResult();
    }
}
