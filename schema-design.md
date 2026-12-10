# Smart Clinic Management System – Database Schema Design

## 1. Database Overview

The Smart Clinic Management System uses **MySQL 8.0**.

Database name: `smart_clinic_db`

The database contains seven tables:

- `users`
- `doctors`
- `patients`
- `appointments`
- `prescriptions`
- `prescription_items`
- `doctor_availability`

## 2. Table Structures

### 2.1 users

Stores authentication information and user roles.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| username | VARCHAR(100) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |
| role | ENUM('ADMIN','DOCTOR','PATIENT') | NOT NULL |
| enabled | BOOLEAN | NOT NULL, DEFAULT TRUE |

### 2.2 doctors

Stores doctor profile information.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| user_id | BIGINT | NOT NULL, UNIQUE, Foreign Key |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| phone | VARCHAR(20) | NULL |
| specialty | VARCHAR(100) | NOT NULL |

### 2.3 patients

Stores patient profile information.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| user_id | BIGINT | NOT NULL, UNIQUE, Foreign Key |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| phone | VARCHAR(20) | NULL |
| date_of_birth | DATE | NULL |
| address | VARCHAR(255) | NULL |

### 2.4 appointments

Stores appointment bookings between doctors and patients.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| doctor_id | BIGINT | NOT NULL, Foreign Key |
| patient_id | BIGINT | NOT NULL, Foreign Key |
| appointment_date | DATE | NOT NULL |
| appointment_time | TIME | NOT NULL |
| status | VARCHAR(30) | NOT NULL |
| reason | TEXT | NULL |

