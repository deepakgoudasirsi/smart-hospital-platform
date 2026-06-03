package com.smarthospital.billing.service;

import com.smarthospital.billing.entity.Invoice;
import com.smarthospital.billing.entity.Payment;
import com.smarthospital.billing.pattern.InvoiceBuilder;
import com.smarthospital.billing.repository.InvoiceRepository;
import com.smarthospital.billing.repository.PaymentRepository;
import com.smarthospital.common.enums.PaymentStatus;
import com.smarthospital.common.events.EventTypes;
import com.smarthospital.common.exception.BusinessException;
import com.smarthospital.common.exception.ResourceNotFoundException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class BillingService {

    private static final String EVENTS_TOPIC = "hospital.billing.events";

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public BillingService(
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public Invoice createInvoice(InvoiceBuilder builder) {
        return invoiceRepository.save(builder.build());
    }

    public Invoice getInvoice(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));
    }

    public List<Invoice> getByPatient(Long patientId) {
        return invoiceRepository.findByPatientId(patientId);
    }

    @Transactional
    public Payment recordPayment(Long invoiceId, BigDecimal amount, String method, String transactionRef) {
        Invoice invoice = getInvoice(invoiceId);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Payment amount must be positive");
        }

        Payment payment = new Payment();
        payment.setInvoiceId(invoiceId);
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        payment.setTransactionRef(transactionRef);
        payment.setStatus(PaymentStatus.PAID);
        payment = paymentRepository.save(payment);

        BigDecimal newPaid = invoice.getPaidAmount().add(amount);
        invoice.setPaidAmount(newPaid);

        if (newPaid.compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setStatus(PaymentStatus.PAID);
            kafkaTemplate.send(EVENTS_TOPIC, Map.of(
                    "event", EventTypes.PAYMENT_COMPLETED,
                    "invoiceId", invoiceId,
                    "patientId", invoice.getPatientId(),
                    "amount", amount
            ));
        } else {
            invoice.setStatus(PaymentStatus.PARTIALLY_PAID);
        }

        invoiceRepository.save(invoice);
        return payment;
    }

    @Transactional
    public Invoice processRefund(Long invoiceId, BigDecimal amount, String reason) {
        Invoice invoice = getInvoice(invoiceId);
        if (amount.compareTo(invoice.getPaidAmount()) > 0) {
            throw new BusinessException("Refund exceeds paid amount");
        }

        invoice.setRefundedAmount(invoice.getRefundedAmount().add(amount));
        invoice.setPaidAmount(invoice.getPaidAmount().subtract(amount));
        invoice.setStatus(PaymentStatus.REFUNDED);

        kafkaTemplate.send(EVENTS_TOPIC, Map.of(
                "event", "payment.refunded",
                "invoiceId", invoiceId,
                "amount", amount,
                "reason", reason != null ? reason : ""
        ));

        return invoiceRepository.save(invoice);
    }
}
