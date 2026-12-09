package com.careflow.opd.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppointmentTest {
    @Test
    void startsBookedAndCanBeMarkedCompleted() {
        var appointment = new Appointment(
                new Patient("Avery Patient", "Female", 35, "555-0101"),
                "Doctor",
                LocalDateTime.now().plusDays(1));

        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());

        appointment.markCompleted();

        assertEquals(AppointmentStatus.COMPLETED, appointment.getStatus());
    }
}
