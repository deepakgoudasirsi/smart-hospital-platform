package com.smarthospital.billing.controller;

import com.smarthospital.billing.entity.Invoice;
import com.smarthospital.billing.entity.Payment;
import com.smarthospital.billing.pattern.InvoiceBuilder;
import com.smarthospital.billing.service.BillingService;
import com.smarthospital.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping("/invoices")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Invoice> createInvoice(@RequestBody Map<String, Object> body) {
        InvoiceBuilder builder = new InvoiceBuilder()
                .patientId(((Number) body.get("patientId")).longValue());
        if (body.containsKey("appointmentId")) {
            builder.appointmentId(((Number) body.get("appointmentId")).longValue());
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("lineItems");
        if (items != null) {
            for (Map<String, Object> item : items) {
                builder.addLine(
                        (String) item.get("description"),
                        ((Number) item.getOrDefault("quantity", 1)).intValue(),
                        new BigDecimal(item.get("unitPrice").toString()));
            }
        }
        return ApiResponse.ok(billingService.createInvoice(builder));
    }

    @GetMapping("/invoices/{id}")
    public ApiResponse<Invoice> getInvoice(@PathVariable Long id) {
        return ApiResponse.ok(billingService.getInvoice(id));
    }

    @GetMapping("/invoices/patient/{patientId}")
    public ApiResponse<List<Invoice>> getByPatient(@PathVariable Long patientId) {
        return ApiResponse.ok(billingService.getByPatient(patientId));
    }

    @PostMapping("/invoices/{id}/payments")
    public ApiResponse<Payment> recordPayment(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(billingService.recordPayment(
                id,
                new BigDecimal(body.get("amount").toString()),
                (String) body.get("paymentMethod"),
                (String) body.get("transactionRef")));
    }

    @PostMapping("/invoices/{id}/refunds")
    public ApiResponse<Invoice> refund(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(billingService.processRefund(
                id,
                new BigDecimal(body.get("amount").toString()),
                (String) body.get("reason")));
    }
}
