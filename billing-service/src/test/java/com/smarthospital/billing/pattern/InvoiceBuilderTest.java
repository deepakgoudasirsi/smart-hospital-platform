package com.smarthospital.billing.pattern;

import com.smarthospital.common.enums.PaymentStatus;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class InvoiceBuilderTest {

    @Test
    void build_calculatesTotalFromLineItems() {
        var invoice = new InvoiceBuilder()
                .patientId(1L)
                .appointmentId(2L)
                .addLine("Consultation", 1, new BigDecimal("150.00"))
                .addLine("Lab Test", 2, new BigDecimal("25.50"))
                .build();

        assertTrue(invoice.getInvoiceNumber().startsWith("INV-"));
        assertEquals(PaymentStatus.PENDING, invoice.getStatus());
        assertEquals(new BigDecimal("201.00"), invoice.getTotalAmount());
        assertEquals(2, invoice.getLineItems().size());
    }
}
