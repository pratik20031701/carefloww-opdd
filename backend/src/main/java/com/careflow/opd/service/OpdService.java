package com.careflow.opd.service;

import com.careflow.opd.dto.*;
import com.careflow.opd.exception.ConflictException;
import com.careflow.opd.exception.ResourceNotFoundException;
import com.careflow.opd.model.Appointment;
import com.careflow.opd.model.AppointmentStatus;
import com.careflow.opd.model.Consultation;
import com.careflow.opd.model.Patient;
import com.careflow.opd.repository.AppointmentRepository;
import com.careflow.opd.repository.ConsultationRepository;
import com.careflow.opd.repository.PatientRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class OpdService {
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final ConsultationRepository consultationRepository;

    public OpdService(PatientRepository patientRepository, AppointmentRepository appointmentRepository,
                      ConsultationRepository consultationRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.consultationRepository = consultationRepository;
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> listPatients(String query) {
        List<Patient> patients = query == null || query.isBlank()
                ? patientRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                : patientRepository.search(query.strip());
        return patients.stream().map(PatientResponse::from).toList();
    }

    public PatientResponse createPatient(CreatePatientRequest request) {
        Patient patient = new Patient(request.name().strip(), request.gender(), request.age(),
                request.phoneNumber().strip());
        return PatientResponse.from(patientRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listAppointments() {
        return appointmentRepository.findAllByOrderByAppointmentDateTimeDesc()
                .stream().map(AppointmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listTodaysAppointments() {
        return appointmentsFor(LocalDate.now()).stream().map(AppointmentResponse::from).toList();
    }

    public AppointmentResponse createAppointment(CreateAppointmentRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found."));
        Appointment appointment = new Appointment(patient, request.doctorName().strip(),
                request.appointmentDateTime());
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    public ConsultationResponse completeConsultation(Long appointmentId, CompleteConsultationRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found."));
        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || consultationRepository.existsByAppointment_Id(appointmentId)) {
            throw new ConflictException("This appointment already has a completed consultation.");
        }

        Consultation consultation = new Consultation(appointment, request.pulse(), request.temperature(),
                request.notes().strip());
        appointment.markCompleted();
        return ConsultationResponse.from(consultationRepository.save(consultation));
    }

    @Transactional(readOnly = true)
    public List<ConsultationResponse> listPatientConsultations(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found.");
        }
        return consultationRepository.findByAppointment_Patient_IdOrderByCompletedAtDesc(patientId)
                .stream().map(ConsultationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ReportSummary getReportSummary() {
        return new ReportSummary(
                patientRepository.count(),
                appointmentRepository.count(),
                appointmentsFor(LocalDate.now()).size(),
                consultationRepository.count());
    }

    @Transactional(readOnly = true)
    public DailyAppointmentReport getDailyAppointmentReport(LocalDate date) {
        LocalDate reportDate = date == null ? LocalDate.now() : date;
        List<Appointment> appointments = appointmentsFor(reportDate);
        long booked = appointments.stream()
                .filter(appointment -> appointment.getStatus() == AppointmentStatus.BOOKED)
                .count();
        long completed = appointments.size() - booked;
        return new DailyAppointmentReport(reportDate, appointments.size(), booked, completed);
    }

    private List<Appointment> appointmentsFor(LocalDate date) {
        return appointmentRepository
                .findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
                        date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }
}
