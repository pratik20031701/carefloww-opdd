# Careflow OPD

A small, demo-ready outpatient department workflow built with Spring Boot, JPA, MySQL, and Angular.

## What is included

- Patient registration with name, gender, age, and phone number.
- Patient directory with live name/phone search.
- Appointment booking and today's schedule.
- Consultation completion with pulse, temperature, and doctor's notes.
- Completed consultation history for each patient.
- Responsive Angular UI, request validation, and readable API error responses.

## Requirements

- Java 25 LTS
- Maven 3.9+
- MySQL 8+ (or the in-memory H2 demo profile)
- Node.js 20.11+ and npm
- Normal-profile login credentials configured with `APP_LOGIN_USERNAME` and `APP_LOGIN_PASSWORD`; the in-memory demo profile defaults to `demo` / `demo`.

## Start the backend

Create a MySQL database and user, or use a local development database named `careflow_opd`. By default, the backend connects to `jdbc:mysql://localhost:3306/careflow_opd` with username `root` and password `password`. Override these defaults using `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables.

## Start the whole app with one command

With Java 25+, Maven 3.9+, and Node.js installed, run these commands from the project root once to install dependencies and then launch both apps:

```powershell
npm install
npm start
```

The launcher starts the backend with the in-memory demo profile, waits for it to be ready, starts Angular, and opens `http://localhost:4200` in your browser. Sign in with `demo` / `demo`. Press Ctrl+C in the terminal to stop both apps. The demo profile loses its data when stopped; do not expose its shared login to untrusted networks or use it with real patient data.

In PowerShell:

```powershell
cd backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
$env:APP_LOGIN_USERNAME = "demo"
$env:APP_LOGIN_PASSWORD = "choose-a-local-password"
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. JPA creates/updates the demo tables automatically.
All API endpoints require HTTP Basic authentication; this demo uses one in-memory account without role-based access.

To run a local demo without MySQL, activate the in-memory profile instead:

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = "demo"
mvn spring-boot:run
```

Log in with username `demo` and password `demo`. Override `APP_LOGIN_USERNAME` and `APP_LOGIN_PASSWORD` if needed. The demo profile stores data in memory; records are lost when the backend stops. Do not expose this shared demo login to untrusted networks or use it with real patient data.
Use HTTPS and stronger credential management before exposing the application beyond local development.

## Start the Angular app

Open a second PowerShell terminal:

```powershell
cd frontend
npm install
npm start
```

Open `http://localhost:4200`. The Angular app calls the backend at `http://localhost:8080/api`.

## API at a glance

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/auth/session` | Validate configured login credentials |
| `GET` | `/api/patients?q=ananya` | List/search patients (omit `q` to list all) |
| `POST` | `/api/patients` | Register a patient |
| `GET` | `/api/appointments` | List all appointments |
| `GET` | `/api/appointments/today` | List today's appointments |
| `POST` | `/api/appointments` | Book an appointment |
| `POST` | `/api/consultations/appointments/{appointmentId}` | Save summary and complete appointment |
| `GET` | `/api/patients/{patientId}/consultations` | View completed visits for a patient |
| `GET` | `/api/reports/summary` | View all-time patient, appointment, and consultation counts |
| `GET` | `/api/reports/daily-appointments?date=2026-12-09` | View booked/completed counts for a day (defaults to today) |

Example request bodies:

```json
{
  "name": "Ananya Sharma",
  "gender": "Female",
  "age": 28,
  "phoneNumber": "+91 98765 43210"
}
```

```json
{
  "patientId": 1,
  "doctorName": "Meera Iyer",
  "appointmentDateTime": "2026-12-10T10:30:00"
}
```

```json
{
  "pulse": 72,
  "temperature": 36.8,
  "notes": "Mild seasonal symptoms. Rest and fluids advised."
}
```

## How the flow works

1. Register a patient. Patient records are persisted by Spring Data JPA.
2. Select that patient and book a doctor/date/time. Appointments begin in `BOOKED` state.
3. Choose a booked appointment in Consultations, enter two vitals and notes, then save. The API persists a consultation and marks its appointment `COMPLETED` in one transaction.
4. Choose the patient in Consultation history to review their completed summaries.

The backend separates HTTP controllers, workflow service, repositories, entities, and API DTOs. The frontend keeps the screens in one responsive standalone Angular component and calls a typed API service.

## Demo boundary

This assignment app uses one configured login account and has no role-based access; it is not production-ready for real patient data. Configure credentials securely, use HTTPS and proper access controls, and review privacy/compliance requirements before using real clinical information.

The admin layout styling is inspired by AdminKit 3.1.0 (MIT); the Angular UI uses its own implementation and does not require AdminKit runtime assets.
