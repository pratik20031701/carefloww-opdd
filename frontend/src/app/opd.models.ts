export interface Patient {
  id: number;
  name: string;
  gender: string;
  age: number;
  phoneNumber: string;
}

export interface Appointment {
  id: number;
  patientId: number;
  patientName: string;
  doctorName: string;
  appointmentDateTime: string;
  status: 'BOOKED' | 'COMPLETED';
}

export interface Consultation {
  id: number;
  appointmentId: number;
  patientId: number;
  patientName: string;
  doctorName: string;
  appointmentDateTime: string;
  pulse: number;
  temperature: number;
  notes: string;
  completedAt: string;
}

export interface AuthSession {
  username: string;
}

export interface ReportSummary {
  totalPatients: number;
  totalAppointments: number;
  appointmentsToday: number;
  completedConsultations: number;
}

export interface DailyAppointmentReport {
  date: string;
  totalAppointments: number;
  bookedAppointments: number;
  completedAppointments: number;
}
