package com.careflow.opd.service;

import com.careflow.opd.dto.CompleteConsultationRequest;
import com.careflow.opd.dto.CreateAppointmentRequest;
import com.careflow.opd.dto.CreatePatientRequest;
import com.careflow.opd.exception.ConflictException;
import com.careflow.opd.exception.ResourceNotFoundException;
import com.careflow.opd.model.Appointment;
import com.careflow.opd.model.AppointmentStatus;
import com.careflow.opd.model.Consultation;
import com.careflow.opd.model.Patient;
import com.careflow.opd.repository.AppointmentRepository;
import com.careflow.opd.repository.ConsultationRepository;
import com.careflow.opd.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OpdServiceTest {
    private static final String PATIENT_NAME = "Avery Patient";
    private PatientRepository patientRepository;
    private AppointmentRepository appointmentRepository;
    private ConsultationRepository consultationRepository;
    private OpdService service;

    @BeforeEach
    void setUp() {
        patientRepository = mock(PatientRepository.class);
        appointmentRepository = mock(AppointmentRepository.class);
        consultationRepository = mock(ConsultationRepository.class);
        service = new OpdService(patientRepository, appointmentRepository, consultationRepository);
    }

    @Test
    void listPatientsWithoutQueryReturnsSortedPatients() {
        Patient patient = patient();
        when(patientRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))).thenReturn(List.of(patient));

        var result = service.listPatients("  ");

        assertEquals(1, result.size());
        assertEquals(PATIENT_NAME, result.get(0).name());
        verify(patientRepository).findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    @Test
    void listPatientsStripsSearchQuery() {
        when(patientRepository.search(PATIENT_NAME)).thenReturn(List.of(patient()));

        var result = service.listPatients("  " + PATIENT_NAME + "  ");

        assertEquals(PATIENT_NAME, result.get(0).name());
        verify(patientRepository).search(PATIENT_NAME);
    }

    @Test
    void createPatientStripsNameAndPhoneNumberBeforeSaving() {
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new CreatePatientRequest("  " + PATIENT_NAME + "  ", "Female", 35, "  555-0101  ");

        var result = service.createPatient(request);

        assertEquals(PATIENT_NAME, result.name());
        assertEquals("555-0101", result.phoneNumber());
    }

    @Test
    void listTodaysAppointmentsQueriesOnlyToday() {
        LocalDate today = LocalDate.now();

        service.listTodaysAppointments();

        verify(appointmentRepository)
                .findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
                        today.atStartOfDay(), today.plusDays(1).atStartOfDay());
    }

    @Test
    void createAppointmentThrowsWhenPatientDoesNotExist() {
        when(patientRepository.findById(41L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.createAppointment(
                new CreateAppointmentRequest(41L, "Doctor", LocalDateTime.now().plusDays(1))));
        verifyNoInteractions(appointmentRepository);
    }

    @Test
    void completeConsultationThrowsWhenAppointmentDoesNotExist() {
        when(appointmentRepository.findById(73L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.completeConsultation(73L, consultationRequest()));
        verifyNoInteractions(consultationRepository);
    }

    @Test
    void completeConsultationRejectsAlreadyCompletedAppointment() {
        Appointment appointment = new Appointment(patient(), "Doctor", LocalDateTime.now().plusDays(1));
        appointment.markCompleted();
        when(appointmentRepository.findById(73L)).thenReturn(Optional.of(appointment));

        assertThrows(ConflictException.class, () -> service.completeConsultation(73L, consultationRequest()));
        verifyNoInteractions(consultationRepository);
    }

    @Test
    void completeConsultationRejectsExistingConsultation() {
        Appointment appointment = new Appointment(patient(), "Doctor", LocalDateTime.now().plusDays(1));
        when(appointmentRepository.findById(73L)).thenReturn(Optional.of(appointment));
        when(consultationRepository.existsByAppointment_Id(73L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.completeConsultation(73L, consultationRequest()));
        verify(consultationRepository).existsByAppointment_Id(73L);
        verify(consultationRepository, never()).save(any(Consultation.class));
    }

    @Test
    void completeConsultationSavesConsultationAndMarksAppointmentCompleted() {
        Appointment appointment = new Appointment(patient(), "Doctor", LocalDateTime.now().plusDays(1));
        when(appointmentRepository.findById(73L)).thenReturn(Optional.of(appointment));
        when(consultationRepository.existsByAppointment_Id(73L)).thenReturn(false);
        when(consultationRepository.save(any(Consultation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.completeConsultation(73L, consultationRequest());

        assertEquals(AppointmentStatus.COMPLETED, appointment.getStatus());
        assertEquals(72, result.pulse());
        assertEquals(new BigDecimal("36.8"), result.temperature());
        assertEquals("Follow-up advised.", result.notes());
        verify(consultationRepository).save(any(Consultation.class));
    }

    @Test
    void listPatientConsultationsThrowsWhenPatientDoesNotExist() {
        when(patientRepository.existsById(41L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.listPatientConsultations(41L));
        verifyNoInteractions(consultationRepository);
    }

    @Test
    void reportSummaryAggregatesOverallAndTodayCounts() {
        when(patientRepository.count()).thenReturn(4L);
        when(appointmentRepository.count()).thenReturn(12L);
        when(consultationRepository.count()).thenReturn(8L);
        LocalDate today = LocalDate.now();
        Appointment booked = appointment(today.atTime(10, 0), false);
        Appointment completed = appointment(today.atTime(11, 0), true);
        when(appointmentRepository
                .findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
                        today.atStartOfDay(), today.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(booked, completed));

        var report = service.getReportSummary();

        assertEquals(4L, report.totalPatients());
        assertEquals(12L, report.totalAppointments());
        assertEquals(2L, report.appointmentsToday());
        assertEquals(8L, report.completedConsultations());
    }

    @Test
    void dailyAppointmentReportCountsBookedAndCompletedAppointments() {
        LocalDate reportDate = LocalDate.of(2026, 12, 9);
        Appointment booked = appointment(reportDate.atTime(10, 0), false);
        Appointment completed = appointment(reportDate.atTime(11, 0), true);
        when(appointmentRepository
                .findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
                        reportDate.atStartOfDay(), reportDate.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(booked, completed));

        var report = service.getDailyAppointmentReport(reportDate);

        assertEquals(reportDate, report.date());
        assertEquals(2L, report.totalAppointments());
        assertEquals(1L, report.bookedAppointments());
        assertEquals(1L, report.completedAppointments());
    }

    @Test
    void dailyAppointmentReportDefaultsToToday() {
        LocalDate today = LocalDate.now();
        when(appointmentRepository
                .findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
                        today.atStartOfDay(), today.plusDays(1).atStartOfDay()))
                .thenReturn(List.of());

        var report = service.getDailyAppointmentReport(null);

        assertEquals(today, report.date());
        assertEquals(0L, report.totalAppointments());
    }

    private static Patient patient() {
        return new Patient(PATIENT_NAME, "Female", 35, "555-0101");
    }

    private static Appointment appointment(LocalDateTime dateTime, boolean completed) {
        Appointment appointment = new Appointment(patient(), "Doctor", dateTime);
        if (completed) appointment.markCompleted();
        return appointment;
    }

    private static CompleteConsultationRequest consultationRequest() {
        return new CompleteConsultationRequest(72, new BigDecimal("36.8"), "  Follow-up advised.  ");
    }
}
