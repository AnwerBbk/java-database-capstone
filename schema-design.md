
# Smart Clinic Management System – Database Schema Design

## 1. Database Overview

The Smart Clinic Management System uses MySQL as its relational database.

The database manages users, doctors, patients, appointments, prescriptions, and doctor availability.

## 2. Database Tables

### 2.1 Users

Stores authentication information and user roles.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| username | VARCHAR(100) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |
| role | ENUM('ADMIN', 'DOCTOR', 'PATIENT') | NOT NULL |
| enabled | BOOLEAN | NOT NULL, DEFAULT TRUE |

### 2.2 Doctors

Stores doctor profile information.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| user_id | BIGINT | Foreign Key, UNIQUE |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| phone | VARCHAR(20) | |
| specialty | VARCHAR(100) | NOT NULL |

### 2.3 Patients

Stores patient profile information.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| user_id | BIGINT | Foreign Key, UNIQUE |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| phone | VARCHAR(20) | |
| date_of_birth | DATE | |
| address | VARCHAR(255) | |

### 2.4 Appointments

Stores appointments booked by patients with doctors.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| doctor_id | BIGINT | Foreign Key |
| patient_id | BIGINT | Foreign Key |
| appointment_date | DATE | NOT NULL |
| appointment_time | TIME | NOT NULL |
| status | VARCHAR(30) | NOT NULL |
| reason | TEXT | |

### 2.5 Prescriptions

Stores medical prescriptions created by doctors.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| appointment_id | BIGINT | Foreign Key |
| doctor_id | BIGINT | Foreign Key |
| patient_id | BIGINT | Foreign Key |
| medication | VARCHAR(255) | NOT NULL |
| dosage | VARCHAR(255) | NOT NULL |
| instructions | TEXT | |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

### 2.6 Doctor_Availability

Stores the available working hours of doctors.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| doctor_id | BIGINT | Foreign Key |
| available_date | DATE | NOT NULL |
| start_time | TIME | NOT NULL |
| end_time | TIME | NOT NULL |

## 3. Relationships

- One User account can be associated with one Doctor profile.
- One User account can be associated with one Patient profile.
- One Doctor can have many Appointments.
- One Patient can book many Appointments.
- One Appointment can have a Prescription.
- One Doctor can have many Availability records.

## 4. Primary Keys and Foreign Keys

- Every table has a primary key named `id`.
- Doctors.user_id references Users.id.
- Patients.user_id references Users.id.
- Appointments.doctor_id references Doctors.id.
- Appointments.patient_id references Patients.id.
- Prescriptions.appointment_id references Appointments.id.
- Prescriptions.doctor_id references Doctors.id.
- Prescriptions.patient_id references Patients.id.
- Doctor_Availability.doctor_id references Doctors.id.

## 5. Database Security

- User passwords must be stored as secure hashes, never as plain text.
- User roles control access to the Admin, Doctor, and Patient portals.
- Foreign keys maintain referential integrity.
- Sensitive patient information must only be accessible to authorized users.

## 6. Reporting Requirements

The database will support the following reports:

- GetDailyAppointmentReportByDoctor
- GetDoctorWithMostPatientsByMonth
- GetDoctorWithMostPatientsByYear

These reports will be implemented using MySQL stored procedures.
