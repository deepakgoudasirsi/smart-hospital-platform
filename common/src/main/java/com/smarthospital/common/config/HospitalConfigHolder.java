package com.smarthospital.common.config;

/**
 * Explicit Singleton pattern (enum-based, thread-safe).
 * Central application constants for all microservices.
 */
public enum HospitalConfigHolder {
    INSTANCE;

    private final String platformName = "Smart Hospital Management Platform";
    private final String defaultCurrency = "USD";
    private final int defaultAppointmentMinutes = 30;

    public String getPlatformName() {
        return platformName;
    }

    public String getDefaultCurrency() {
        return defaultCurrency;
    }

    public int getDefaultAppointmentMinutes() {
        return defaultAppointmentMinutes;
    }
}
