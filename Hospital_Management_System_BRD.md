# **Business Requirements Document (BRD)**

**Project:** Hospital Management System (Mid-Level)

------------------------------------------------------------------------

## **1. Project Overview**

The mid-level Hospital Management System (HMS) aims to support hospital
operations such as patient registration, doctor management, appointment
scheduling, and visit documentation --- without advanced features like
notifications, role-based access control, or time-slot scheduling.

------------------------------------------------------------------------

## **2. Business Objectives**

-   Enable staff to register and manage patient data.\
-   Allow easy appointment booking between patients and doctors.\
-   Help doctors track their schedules and document visit notes.\
-   Provide an admin view of all appointments.

------------------------------------------------------------------------

## **3. User Roles**

  **Role**   **Permissions**
  ---------- -------------------------------------------
  Admin      Manage doctors, view all appointments.
  Staff      Register patients, schedule appointments.
  Doctor     View schedule, add visit notes.

------------------------------------------------------------------------

## **4. Functional Requirements**

### **4.1 Patient Management**

-   Add, update, delete patient records.\
-   Search patients by name or phone.\
-   Store personal details (name, gender, DOB, contact).

### **4.2 Doctor Management**

-   Add, update, delete doctors.\
-   Assign specialties (e.g., Cardiology, Pediatrics).\
-   View doctor list by specialty.

### **4.3 Appointment Booking**

-   Select doctor, patient, date, time, and reason.\
-   Save appointment with status: **CONFIRMED**, **CANCELLED**,
    **COMPLETED**.\
-   View appointment list by doctor or patient.

### **4.4 Doctor Visit Notes**

-   Allow doctors to enter summary, diagnosis, and prescription after
    visit.\
-   Link notes to appointments and patients.

### **4.5 Admin Appointment View**

-   Admin can view all appointments.\
-   Filter by doctor, patient, or date.\
-   Cancel or reassign appointments if needed.

------------------------------------------------------------------------

## **5. Non-Functional Requirements**

-   System should store data with accuracy and reliability.\
-   Pages should load quickly and be user-friendly.\
-   The application should be easy to deploy and maintain.

------------------------------------------------------------------------

## **6. Database Entities**

  **Entity**    **Key Fields**
  ------------- ---------------------------------------------------
  Patient       id, name, phone, dob, gender
  Doctor        id, name, specialty
  Appointment   id, patientId, doctorId, dateTime, reason, status
  VisitNote     id, appointmentId, doctorId, summary, diagnosis

------------------------------------------------------------------------

## **7. Features Not Included (for Mid-Level Scope)**

-   Email/SMS notifications.\
-   Slot time conflict detection and dynamic scheduling engine.\
-   Role-based login and authentication.\
-   Dashboards and analytics.\
-   Attachments or medical report uploads.

------------------------------------------------------------------------

## **8. Final Feature Summary**

■ Patient CRUD\
■ Doctor CRUD\
■ Appointment CRUD\
■ Visit Notes (Doctor Panel)\
■ Admin View of Appointments\
■ Notifications / Reminders\
■ Scheduling Engine\
■ Reports / Dashboards
