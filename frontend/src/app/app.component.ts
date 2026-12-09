import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { Appointment, Consultation, DailyAppointmentReport, Patient, ReportSummary } from './opd.models';
import { OpdApiService } from './opd-api.service';

type Screen = 'patients' | 'appointments' | 'consultation' | 'reports';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  private readonly api = inject(OpdApiService);

  isAuthenticated = false;
  currentUser = '';
  loginDraft = { username: '', password: '' };
  loginError = '';
  loginBusy = false;
  sidebarCollapsed = false;
  sidebarOpen = false;
  screen: Screen = 'patients';
  patients: Patient[] = [];
  appointments: Appointment[] = [];
  allAppointments: Appointment[] = [];
  consultations: Consultation[] = [];
  reportSummary: ReportSummary | null = null;
  dailyReport: DailyAppointmentReport | null = null;
  reportDate = this.defaultReportDate();
  reportsLoading = false;
  searchTerm = '';
  errorMessage = '';
  successMessage = '';
  saving = false;
  selectedPatientId: number | null = null;
  selectedAppointmentId: number | null = null;

  patientDraft = { name: '', gender: 'Female', age: 0, phoneNumber: '' };
  appointmentDraft = { patientId: null as number | null, doctorName: '', appointmentDateTime: this.defaultDateTime() };
  consultationDraft = { pulse: 72, temperature: 36.8, notes: '' };

  async login(): Promise<void> {
    this.loginError = '';
    this.loginBusy = true;
    try {
      const session = await firstValueFrom(this.api.login(
        this.loginDraft.username.trim(),
        this.loginDraft.password
      ));
      this.currentUser = session.username;
      this.isAuthenticated = true;
      this.loginDraft.password = '';
      void this.loadDashboard();
    } catch (error: unknown) {
      this.loginError = error instanceof HttpErrorResponse && error.status === 401
        ? 'Username or password is incorrect.'
        : 'Could not sign in. Check that the backend is running.';
    } finally {
      this.loginBusy = false;
    }
  }

  logout(): void {
    this.api.logout();
    this.isAuthenticated = false;
    this.sidebarOpen = false;
    this.currentUser = '';
    this.loginDraft = { username: '', password: '' };
    this.patients = [];
    this.appointments = [];
    this.allAppointments = [];
    this.consultations = [];
    this.reportSummary = null;
    this.dailyReport = null;
    this.screen = 'patients';
    this.clearMessages();
  }

  get pendingAppointments(): Appointment[] {
    return this.allAppointments.filter(appointment => appointment.status === 'BOOKED');
  }

  get today(): Date {
    return new Date();
  }

  get hour(): number {
    return new Date().getHours();
  }

  get minimumDateTime(): string {
    const now = new Date();
    return new Date(now.getTime() - now.getTimezoneOffset() * 60_000).toISOString().slice(0, 16);
  }

  get completedToday(): number {
    return this.appointments.filter(appointment => appointment.status === 'COMPLETED').length;
  }

  get selectedAppointment(): Appointment | undefined {
    return this.allAppointments.find(appointment => appointment.id === this.selectedAppointmentId);
  }

  get sidebarExpanded(): boolean {
    return window.matchMedia('(max-width: 800px)').matches ? this.sidebarOpen : !this.sidebarCollapsed;
  }

  async loadDashboard(): Promise<void> {
    this.errorMessage = '';
    try {
      const [patients, appointments, allAppointments] = await Promise.all([
        firstValueFrom(this.api.getPatients()),
        firstValueFrom(this.api.getTodaysAppointments()),
        firstValueFrom(this.api.getAppointments())
      ]);
      this.patients = patients;
      this.appointments = appointments;
      this.allAppointments = allAppointments;
      if (!this.selectedAppointmentId || !this.pendingAppointments.some(item => item.id === this.selectedAppointmentId)) {
        this.selectedAppointmentId = this.pendingAppointments[0]?.id ?? null;
      }
    } catch (error: unknown) {
      this.showError(error, 'Could not load OPD data. Check that the backend is running.');
    }
  }

  async searchPatients(): Promise<void> {
    this.errorMessage = '';
    try {
      this.patients = await firstValueFrom(this.api.getPatients(this.searchTerm));
    } catch (error: unknown) {
      this.showError(error, 'Patient search failed.');
    }
  }

  async registerPatient(): Promise<void> {
    this.clearMessages();
    this.saving = true;
    try {
      const patient = await firstValueFrom(this.api.createPatient({
        ...this.patientDraft,
        name: this.patientDraft.name.trim(),
        phoneNumber: this.patientDraft.phoneNumber.trim()
      }));
      this.patientDraft = { name: '', gender: 'Female', age: 0, phoneNumber: '' };
      if (this.searchTerm.trim()) {
        void this.searchPatients();
      } else {
        this.patients = [...this.patients, patient].sort((first, second) => first.name.localeCompare(second.name));
      }
      this.successMessage = 'Patient registered successfully.';
    } catch (error: unknown) {
      this.showError(error, 'Could not register patient.');
    } finally {
      this.saving = false;
    }
  }

  async bookAppointment(): Promise<void> {
    if (this.appointmentDraft.patientId === null) return;
    this.clearMessages();
    this.saving = true;
    try {
      const appointment = await firstValueFrom(this.api.createAppointment({
        patientId: this.appointmentDraft.patientId,
        doctorName: this.appointmentDraft.doctorName.trim(),
        appointmentDateTime: this.appointmentDraft.appointmentDateTime
      }));
      this.allAppointments = [appointment, ...this.allAppointments]
        .sort((first, second) => second.appointmentDateTime.localeCompare(first.appointmentDateTime));
      if (appointment.appointmentDateTime.startsWith(this.defaultReportDate())) {
        this.appointments = [...this.appointments, appointment]
          .sort((first, second) => first.appointmentDateTime.localeCompare(second.appointmentDateTime));
      }
      this.selectedAppointmentId = this.pendingAppointments[0]?.id ?? null;
      this.appointmentDraft = {
        patientId: null,
        doctorName: '',
        appointmentDateTime: this.defaultDateTime()
      };
      this.successMessage = 'Appointment booked successfully.';
    } catch (error: unknown) {
      this.showError(error, 'Could not book appointment.');
    } finally {
      this.saving = false;
    }
  }

  async completeConsultation(): Promise<void> {
    if (this.selectedAppointmentId === null) return;
    this.clearMessages();
    this.saving = true;
    try {
      const result = await firstValueFrom(this.api.completeConsultation(this.selectedAppointmentId, {
        ...this.consultationDraft,
        notes: this.consultationDraft.notes.trim()
      }));
      const historyAlreadyLoaded = this.selectedPatientId === result.patientId;
      const markCompleted = (appointment: Appointment): Appointment =>
        appointment.id === result.appointmentId ? { ...appointment, status: 'COMPLETED' } : appointment;
      this.allAppointments = this.allAppointments.map(markCompleted);
      this.appointments = this.appointments.map(markCompleted);
      this.selectedAppointmentId = this.pendingAppointments[0]?.id ?? null;
      if (historyAlreadyLoaded) {
        this.consultations = [result, ...this.consultations.filter(item => item.id !== result.id)];
      } else {
        void this.loadConsultations(result.patientId);
      }
      this.consultationDraft = { pulse: 72, temperature: 36.8, notes: '' };
      this.successMessage = 'Consultation saved and marked complete.';
    } catch (error: unknown) {
      this.showError(error, 'Could not save consultation.');
    } finally {
      this.saving = false;
    }
  }

  async loadConsultations(patientId: number | null): Promise<void> {
    this.selectedPatientId = patientId;
    this.consultations = [];
    if (patientId === null) return;
    try {
      this.consultations = await firstValueFrom(this.api.getPatientConsultations(patientId));
    } catch (error: unknown) {
      this.showError(error, 'Could not load consultation history.');
    }
  }

  async loadReports(): Promise<void> {
    this.reportsLoading = true;
    this.errorMessage = '';
    try {
      const [summary, dailyReport] = await Promise.all([
        firstValueFrom(this.api.getReportSummary()),
        firstValueFrom(this.api.getDailyAppointmentReport(this.reportDate))
      ]);
      this.reportSummary = summary;
      this.dailyReport = dailyReport;
    } catch (error: unknown) {
      this.showError(error, 'Could not load reports.');
    } finally {
      this.reportsLoading = false;
    }
  }

  setScreen(screen: Screen): void {
    this.screen = screen;
    this.sidebarOpen = false;
    this.clearMessages();
    if (screen === 'reports') void this.loadReports();
  }

  toggleSidebar(): void {
    if (window.matchMedia('(max-width: 800px)').matches) {
      this.sidebarOpen = !this.sidebarOpen;
    } else {
      this.sidebarCollapsed = !this.sidebarCollapsed;
    }
  }

  dismissMessage(): void {
    this.clearMessages();
  }

  private defaultDateTime(): string {
    const date = new Date(Date.now() + 60 * 60 * 1000);
    date.setMinutes(date.getMinutes() < 30 ? 30 : 0, 0, 0);
    if (date.getMinutes() === 0) date.setHours(date.getHours() + 1);
    const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
    return local.toISOString().slice(0, 16);
  }

  private defaultReportDate(): string {
    const now = new Date();
    const local = new Date(now.getTime() - now.getTimezoneOffset() * 60_000);
    return local.toISOString().slice(0, 10);
  }

  private showError(error: unknown, fallback: string): void {
    const response = error instanceof HttpErrorResponse ? error.error as { message?: string } : null;
    this.errorMessage = response?.message ?? fallback;
  }

  private clearMessages(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }
}
