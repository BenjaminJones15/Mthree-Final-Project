package com.example.restaurant.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Talks to the PayPal REST API (Orders v2). The client secret never leaves the
 * server; the browser only ever sees the PayPal order id.
 */
@Service
public class PayPalService {

    /** The parts of a completed capture that we store against our order. */
    public record CaptureResult(String captureId, String payerEmail, BigDecimal amount) {
    }

    private final RestClient http;
    private final String clientId;
    private final String clientSecret;
    private final String currency;

    public PayPalService(
            @Value("${paypal.base-url}") String baseUrl,
            @Value("${paypal.client-id}") String clientId,
            @Value("${paypal.client-secret}") String clientSecret,
            @Value("${paypal.currency}") String currency) {
        this.http = RestClient.builder().baseUrl(baseUrl).build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.currency = currency;
    }

    /** Creates a PayPal order for the given total and returns its id. */
    public String createOrder(BigDecimal total) {
        try {
            JsonNode body = require(http.post()
                    .uri("/v2/checkout/orders")
                    .headers(h -> h.setBearerAuth(accessToken()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "intent", "CAPTURE",
                            "purchase_units", List.of(Map.of(
                                    "amount", Map.of(
                                            "currency_code", currency,
                                            "value", format(total))))))
                    .retrieve()
                    .body(JsonNode.class));
            return body.path("id").asText();
        } catch (RestClientException e) {
            throw new IllegalStateException("Could not create PayPal order: " + e.getMessage(), e);
        }
    }

    /**
     * Captures an approved PayPal order. Before taking the money it checks that
     * the PayPal order is for exactly {@code expectedTotal}, so a client cannot
     * settle our order with a PayPal order of a different amount.
     */
    public CaptureResult captureOrder(String paypalOrderId, BigDecimal expectedTotal) {
        try {
            String token = accessToken();

            JsonNode existing = require(http.get()
                    .uri("/v2/checkout/orders/{id}", paypalOrderId)
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .body(JsonNode.class));
            JsonNode requested = existing.path("purchase_units").path(0).path("amount");
            if (!currency.equals(requested.path("currency_code").asText())
                    || new BigDecimal(requested.path("value").asText("0")).compareTo(expectedTotal) != 0) {
                throw new IllegalStateException("PayPal order amount does not match the order total");
            }

            JsonNode captured = require(http.post()
                    .uri("/v2/checkout/orders/{id}/capture", paypalOrderId)
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of())
                    .retrieve()
                    .body(JsonNode.class));

            JsonNode capture = captured.path("purchase_units").path(0).path("payments").path("captures").path(0);
            if (!"COMPLETED".equals(captured.path("status").asText())
                    || !"COMPLETED".equals(capture.path("status").asText())) {
                throw new IllegalStateException("PayPal payment was not completed (status: "
                        + captured.path("status").asText() + ")");
            }

            return new CaptureResult(
                    capture.path("id").asText(),
                    captured.path("payer").path("email_address").asText(null),
                    new BigDecimal(capture.path("amount").path("value").asText()));
        } catch (RestClientException e) {
            throw new IllegalStateException("PayPal request failed: " + e.getMessage(), e);
        }
    }

    private String accessToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        JsonNode body = require(http.post()
                .uri("/v1/oauth2/token")
                .headers(h -> h.setBasicAuth(clientId, clientSecret))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(JsonNode.class));
        return body.path("access_token").asText();
    }

    private static JsonNode require(JsonNode body) {
        if (body == null)
            throw new IllegalStateException("Empty response from PayPal");
        return body;
    }

    private static String format(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
