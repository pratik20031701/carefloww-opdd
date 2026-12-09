package com.careflow.opd.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultations")
public class Consultation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @Column(nullable = false)
    private Integer pulse;

    @Column(nullable = false, precision = 4, scale = 1)
    private BigDecimal temperature;

    @Column(nullable = false, length = 1000)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime completedAt;

    protected Consultation() {}

    public Consultation(Appointment appointment, Integer pulse, BigDecimal temperature, String notes) {
        this.appointment = appointment;
        this.pulse = pulse;
        this.temperature = temperature;
        this.notes = notes;
        this.completedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public Integer getPulse() { return pulse; }
    public BigDecimal getTemperature() { return temperature; }
    public String getNotes() { return notes; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
