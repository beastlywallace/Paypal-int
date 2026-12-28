package com.payment.paypal.controller;

import com.payment.paypal.service.PaypalService;
import com.paypal.sdk.exceptions.ApiException;
import com.paypal.sdk.models.LinkDescription;
import com.paypal.sdk.models.Order;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequiredArgsConstructor
@Slf4j
public class PaypalController {

    private final PaypalService paypalService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/payment/create")
    public RedirectView createPayment(
            @RequestParam("method") String method,
            @RequestParam("amount") String amount,
            @RequestParam("currency") String currency,
            @RequestParam(value = "description", defaultValue = "Payment description") String description
    ) {
        try {
            BigDecimal parsedAmount = new BigDecimal(amount.trim());
            if (parsedAmount.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("Invalid payment amount: {}", amount);
                return new RedirectView("/payment/error");
            }

            String cancelUrl = "http://localhost:8080/payment/cancel";
            String successUrl = "http://localhost:8080/payment/success";

            Order order = paypalService.createOrder(
                    parsedAmount.doubleValue(),
                    currency,
                    method,
                    "CAPTURE",
                    description,
                    cancelUrl,
                    successUrl
            );

            List<LinkDescription> links = order != null ? order.getLinks() : null;
            if (links != null) {
                for (LinkDescription link : links) {
                    if ("approve".equals(link.getRel()) && link.getHref() != null) {
                        return new RedirectView(link.getHref());
                    }
                }
            }

            log.warn("No approval link found in PayPal order response: {}", order);
        } catch (NumberFormatException e) {
            log.warn("Non-numeric amount submitted: {}", amount, e);
        } catch (ApiException | IOException e) {
            log.error("Error creating PayPal order", e);
        }

        return new RedirectView("/payment/error");
    }

    @GetMapping("/payment/success")
    public String paymentSuccess(@RequestParam("token") String orderId) {
        try {
            paypalService.captureOrder(orderId);
            return "paymentSuccess";
        } catch (ApiException | IOException e) {
            log.error("Error capturing PayPal order {}", orderId, e);
            return "paymentError";
        }
    }

    @GetMapping("/payment/cancel")
    public String paymentCancel() {
        return "paymentCancel";
    }

    @GetMapping("/payment/error")
    public String paymentError() {
        return "paymentError";
    }
}