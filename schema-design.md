# Smart Clinic Management System – Database Schema Design

## 1. Database Overview

The Smart Clinic Management System uses **MySQL 8.0**.

**Database name:** `smart_clinic_db`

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
| enabled | TINYINT(1) | NOT NULL, DEFAULT 1 |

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

### 2.5 prescriptions

Stores medical prescriptions associated with appointments.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| appointment_id | BIGINT | NOT NULL, UNIQUE, Foreign Key |
| instructions | TEXT | NULL |
| created_at | TIMESTAMP | NULL, DEFAULT CURRENT_TIMESTAMP |

### 2.6 prescription_items

Stores the medication items belonging to each prescription.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| prescription_id | BIGINT | NOT NULL, Foreign Key |
| medication | VARCHAR(255) | NOT NULL |
| dosage | VARCHAR(255) | NOT NULL |
| instructions | TEXT | NULL |

### 2.7 doctor_availability

Stores the availability schedule of doctors.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| doctor_id | BIGINT | NOT NULL, Foreign Key |
| available_date | DATE | NOT NULL |
| start_time | TIME | NOT NULL |
| end_time | TIME | NOT NULL |

## 3. Relationships and Foreign Keys

The database uses foreign keys to maintain referential integrity between related tables.

| Foreign Key | Referencing Table | Referenced Table | Referenced Column |
|---|---|---|---|
| fk_doctors_users | doctors | users | id |
| fk_patients_users | patients | users | id |
| fk_appointments_doctors | appointments | doctors | id |
| fk_appointments_patients | appointments | patients | id |
| fk_availability_doctors | doctor_availability | doctors | id |
| fk_prescriptions_appointments | prescriptions | appointments | id |
| fk_items_prescriptions | prescription_items | prescriptions | id |

### Relationship Description

- One user can be associated with one doctor profile.
- One user can be associated with one patient profile.
- One doctor can have multiple appointments.
- One patient can have multiple appointments.
- One doctor can have multiple availability records.
- One appointment can have at most one prescription.
- One prescription can contain multiple prescription items.

The `user_id` columns in `doctors` and `patients` are unique, ensuring that each profile is associated with at most one user account.

The `appointment_id` column in `prescriptions` is unique, ensuring that an appointment cannot have multiple prescriptions.

## 4. Referential Actions

The foreign key constraints enforce the following rules:

| Foreign Key | ON UPDATE | ON DELETE |
|---|---|---|
| fk_appointments_doctors | NO ACTION | NO ACTION |
| fk_appointments_patients | NO ACTION | NO ACTION |
| fk_availability_doctors | NO ACTION | NO ACTION |
| fk_doctors_users | NO ACTION | NO ACTION |
| fk_patients_users | NO ACTION | NO ACTION |
| fk_items_prescriptions | NO ACTION | CASCADE |
| fk_prescriptions_appointments | NO ACTION | NO ACTION |

**Important:** Deleting a prescription automatically deletes its associated prescription items because of `ON DELETE CASCADE`.

The other relationships prevent deleting a referenced parent record while dependent records still exist.

## 5. Database Integrity

The database uses:

- Primary keys to uniquely identify records.
- Foreign keys to enforce relationships between tables.
- UNIQUE constraints to prevent duplicate usernames, emails, and profile associations.
- NOT NULL constraints for mandatory fields.
- DEFAULT values for selected columns, such as `users.enabled` and `prescriptions.created_at`.

This schema provides the relational foundation for authentication, doctor and patient management, appointment booking, prescription management, and doctor availability.
