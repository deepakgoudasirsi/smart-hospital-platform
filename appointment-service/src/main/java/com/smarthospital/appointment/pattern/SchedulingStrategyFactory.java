package com.smarthospital.appointment.pattern;

import com.smarthospital.common.enums.AppointmentType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/** Factory pattern for scheduling strategies. */
@Component
public class SchedulingStrategyFactory {

    private final SchedulingStrategy inPerson;
    private final SchedulingStrategy telemedicine;

    public SchedulingStrategyFactory(
            @Qualifier("inPersonScheduling") SchedulingStrategy inPerson,
            @Qualifier("telemedicineScheduling") SchedulingStrategy telemedicine) {
        this.inPerson = inPerson;
        this.telemedicine = telemedicine;
    }

    public SchedulingStrategy getStrategy(AppointmentType type) {
        return type == AppointmentType.TELEMEDICINE ? telemedicine : inPerson;
    }
}
