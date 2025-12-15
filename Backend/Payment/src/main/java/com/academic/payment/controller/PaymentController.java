package com.academic.payment.controller;


import com.academic.payment.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:5173") // Allow React to connect
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // 1. Frontend calls this to start payment
    @PostMapping("/initiate")
    public Map<String, Object> initiate(@RequestBody Map<String, Object> payload) {
        String gateway = (String) payload.get("gateway");
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());
        String userId = (String) payload.get("userId");

        return paymentService.initiatePayment(gateway, amount, userId);
    }

    // 2. Khalti calls this after payment
    @GetMapping("/callback/khalti")
    public void khaltiCallback(@RequestParam String pidx, HttpServletResponse response) throws IOException {
        paymentService.verifyKhalti(pidx);
        response.sendRedirect("http://localhost:5173/success");
    }

    // 3. eSewa calls this after payment
    @GetMapping("/callback/esewa")
    public void esewaCallback(@RequestParam String data, HttpServletResponse response) throws IOException {
        paymentService.verifyEsewa(data);
        response.sendRedirect("http://localhost:5173/success");
    }
}
