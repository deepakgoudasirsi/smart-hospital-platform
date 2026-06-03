package com.smarthospital.billing.pattern;

import com.smarthospital.billing.entity.Invoice;
import com.smarthospital.billing.entity.InvoiceLineItem;
import com.smarthospital.common.enums.PaymentStatus;
import java.math.BigDecimal;
import java.util.UUID;

/** Builder pattern for invoice creation. */
public class InvoiceBuilder {

    private final Invoice invoice = new Invoice();

    public InvoiceBuilder() {
        invoice.setInvoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        invoice.setStatus(PaymentStatus.PENDING);
    }

    public InvoiceBuilder patientId(Long patientId) {
        invoice.setPatientId(patientId);
        return this;
    }

    public InvoiceBuilder appointmentId(Long appointmentId) {
        invoice.setAppointmentId(appointmentId);
        return this;
    }

    public InvoiceBuilder addLine(String description, int qty, BigDecimal unitPrice) {
        InvoiceLineItem item = new InvoiceLineItem();
        item.setDescription(description);
        item.setQuantity(qty);
        item.setUnitPrice(unitPrice);
        invoice.getLineItems().add(item);
        return this;
    }

    public Invoice build() {
        BigDecimal total = invoice.getLineItems().stream()
                .map(InvoiceLineItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        invoice.setTotalAmount(total);
        return invoice;
    }
}
