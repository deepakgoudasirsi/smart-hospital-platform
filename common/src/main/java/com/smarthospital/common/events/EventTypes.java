package com.smarthospital.common.events;

public final class EventTypes {
    public static final String APPOINTMENT_BOOKED = "appointment.booked";
    public static final String APPOINTMENT_CANCELLED = "appointment.cancelled";
    public static final String APPOINTMENT_RESCHEDULED = "appointment.rescheduled";
    public static final String PAYMENT_COMPLETED = "payment.completed";
    public static final String PRESCRIPTION_ISSUED = "prescription.issued";
    public static final String STOCK_LOW = "pharmacy.stock.low";
    public static final String PATIENT_REGISTERED = "patient.registered";

    private EventTypes() {}
}
