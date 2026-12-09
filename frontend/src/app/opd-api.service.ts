import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { Appointment, AuthSession, Consultation, DailyAppointmentReport, Patient, ReportSummary } from './opd.models';

@Injectable({ providedIn: 'root' })
export class OpdApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api';
  private authorizationHeader: string | null = null;

  login(username: string, password: string): Observable<AuthSession> {
    const authorization = `Basic ${btoa(`${username}:${password}`)}`;
    return this.http.get<AuthSession>(`${this.baseUrl}/auth/session`, {
      headers: new HttpHeaders({ Authorization: authorization })
    }).pipe(tap(() => this.authorizationHeader = authorization));
  }

  logout(): void {
    this.authorizationHeader = null;
  }

  getPatients(query = ''): Observable<Patient[]> {
    let params = new HttpParams();
    if (query.trim()) params = params.set('q', query.trim());
    return this.http.get<Patient[]>(`${this.baseUrl}/patients`, {
      params,
      headers: this.authorizationHeaders()
    });
  }

  createPatient(patient: Omit<Patient, 'id'>): Observable<Patient> {
    return this.http.post<Patient>(`${this.baseUrl}/patients`, patient, {
      headers: this.authorizationHeaders()
    });
  }

  getTodaysAppointments(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments/today`, {
      headers: this.authorizationHeaders()
    });
  }

  getAppointments(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments`, {
      headers: this.authorizationHeaders()
    });
  }

  createAppointment(appointment: {
    patientId: number;
    doctorName: string;
    appointmentDateTime: string;
  }): Observable<Appointment> {
    return this.http.post<Appointment>(`${this.baseUrl}/appointments`, appointment, {
      headers: this.authorizationHeaders()
    });
  }

  completeConsultation(appointmentId: number, consultation: {
    pulse: number;
    temperature: number;
    notes: string;
  }): Observable<Consultation> {
    return this.http.post<Consultation>(
      `${this.baseUrl}/consultations/appointments/${appointmentId}`, consultation,
      { headers: this.authorizationHeaders() }
    );
  }

  getPatientConsultations(patientId: number): Observable<Consultation[]> {
    return this.http.get<Consultation[]>(`${this.baseUrl}/patients/${patientId}/consultations`, {
      headers: this.authorizationHeaders()
    });
  }

  getReportSummary(): Observable<ReportSummary> {
    return this.http.get<ReportSummary>(`${this.baseUrl}/reports/summary`, {
      headers: this.authorizationHeaders()
    });
  }

  getDailyAppointmentReport(date: string): Observable<DailyAppointmentReport> {
    const params = new HttpParams().set('date', date);
    return this.http.get<DailyAppointmentReport>(`${this.baseUrl}/reports/daily-appointments`, {
      params,
      headers: this.authorizationHeaders()
    });
  }

  private authorizationHeaders(): HttpHeaders {
    return this.authorizationHeader
      ? new HttpHeaders({ Authorization: this.authorizationHeader })
      : new HttpHeaders();
  }
}
