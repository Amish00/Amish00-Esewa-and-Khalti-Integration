package com.academic.payment.service;


import com.academic.payment.entity.Payment;
import com.academic.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${esewa.merchant.code}") private String esewaMerchantCode;
    @Value("${esewa.secret.key}") private String esewaSecretKey;
    @Value("${esewa.base.url}") private String esewaBaseUrl;

    @Value("${khalti.secret.key}") private String khaltiSecretKey;
    @Value("${khalti.base.url}") private String khaltiBaseUrl;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Map<String, Object> initiatePayment(String gateway, BigDecimal amount, String userId) {
        // 1. Create a unique Transaction ID
        String transactionId = UUID.randomUUID().toString();

        // 2. Save "PENDING" status to Database
        Payment payment = new Payment();
        payment.setTransactionId(transactionId);
        payment.setGateway(gateway);
        payment.setAmount(amount);
        payment.setStatus("PENDING");
        payment.setUserId(userId);
        paymentRepository.save(payment);

        // 3. Route to correct gateway
        if ("esewa".equalsIgnoreCase(gateway)) {
            return getEsewaConfig(payment);
        } else if ("khalti".equalsIgnoreCase(gateway)) {
            return getKhaltiConfig(payment);
        }
        throw new RuntimeException("Invalid Gateway");
    }

    // --- eSewa Logic ---
    private Map<String, Object> getEsewaConfig(Payment payment) {
        String amount = payment.getAmount().setScale(2, java.math.RoundingMode.HALF_UP).toString();

        // Signature: total_amount,transaction_uuid,product_code
        String dataToSign = "total_amount=" + amount + ",transaction_uuid=" + payment.getTransactionId() + ",product_code=" + esewaMerchantCode;
        String signature = generateHmacSha256(dataToSign, esewaSecretKey);

        Map<String, String> params = new HashMap<>();
        params.put("amount", amount);
        params.put("tax_amount", "0");
        params.put("total_amount", amount);
        params.put("transaction_uuid", payment.getTransactionId());
        params.put("product_code", esewaMerchantCode);
        params.put("product_service_charge", "0");
        params.put("product_delivery_charge", "0");
        params.put("success_url", "http://localhost:8080/api/payment/callback/esewa"); // Backend handles callback
        params.put("failure_url", "http://localhost:3000/failure");
        params.put("signed_field_names", "total_amount,transaction_uuid,product_code");
        params.put("signature", signature);

        return Map.of("gateway", "esewa", "url", esewaBaseUrl, "params", params);
    }

    // --- Khalti Logic ---
    private Map<String, Object> getKhaltiConfig(Payment payment) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Key " + khaltiSecretKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("return_url", "http://localhost:8080/api/payment/callback/khalti");
        body.put("website_url", "http://localhost:3000");
        // Khalti expects amount in Paisa (multiply by 100)
        body.put("amount", payment.getAmount().multiply(BigDecimal.valueOf(100)).longValue());
        body.put("purchase_order_id", payment.getTransactionId());
        body.put("purchase_order_name", "Video Subscription");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        // Call Khalti API
        ResponseEntity<Map> response = restTemplate.postForEntity(khaltiBaseUrl + "/epayment/initiate/", entity, Map.class);

        Map<String, Object> resBody = response.getBody();

        // Update DB with Khalti's PIDX
        payment.setPidx((String) resBody.get("pidx"));
        paymentRepository.save(payment);

        return Map.of("gateway", "khalti", "payment_url", resBody.get("payment_url"));
    }

    // --- Verification Logic ---
    public void verifyKhalti(String pidx) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Key " + khaltiSecretKey);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<Map> response = restTemplate.exchange(khaltiBaseUrl + "/epayment/lookup/?pidx=" + pidx, HttpMethod.POST, entity, Map.class);

        if ("Completed".equals(response.getBody().get("status"))) {
            Payment payment = paymentRepository.findByPidx(pidx).orElseThrow();
            payment.setStatus("SUCCESS");
            paymentRepository.save(payment);
        }
    }

    public void verifyEsewa(String encodedData) {
        // eSewa sends Base64 encoded JSON on success
        byte[] decoded = Base64.getDecoder().decode(encodedData);
        String jsonStr = new String(decoded);
        // In real app: Parse JSON, extract transaction_uuid, verify amount
        // For simplicity: We mark the transaction as success
        System.out.println("eSewa Verify: " + jsonStr);
        // Note: You should update the DB status here based on transaction_uuid inside jsonStr
    }

    // --- Helper: Generate Signature ---
    private String generateHmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
