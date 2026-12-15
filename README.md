# CitaFacil-Barberia
Android mobile application for managing barbershop appointments and services.

## Project Description

CitaFácil is an Android mobile application designed to simplify appointment management for barbershops. It allows the barbershop administrator to organize client appointments, manage offered services, and keep better control of working hours.

The application enables registering, searching, updating, and deleting appointments, as well as viewing the agenda. It also provides options for viewing the barbershop location on a map.

## General Objective

Develop an Android mobile application that facilitates the management and organization of barbershop appointments through tools to handle clients, services, and scheduling.

## Main User

Barbershop administrator or manager.

## Task 6 - Latest Changes

- **Local SQLite Database Persistence**: Implemented native Android `SQLiteOpenHelper` database persistence (`citafacil.db`) through `SqliteAppointmentHelper` and `SqliteAppointmentRepository`.
- **Complete CRUD Functionality**: Implemented Create, Read, Update, and Delete operations for client appointments connected to local SQLite storage.
- **Sequential Ticket IDs**: Auto-generates sequential numeric IDs (1, 2, 3...) like taking a ticket, making appointment tracking and searching simple and intuitive.
- **Dynamic Agenda Activity**: Integrated `AgendaActivity` directly with SQLite to dynamically list all scheduled appointments, supporting item clicks for editing or deleting.
- **Dynamic Main Dashboard**: Updated `MainActivity` to query SQLite in real time, displaying the exact appointment count, upcoming appointment details, current date, and dynamic time-of-day greetings (GOOD MORNING / AFTERNOON / EVENING).
- **Date/Time Pickers & Real-Time Validation**:
  - Native `DatePickerDialog` with `minDate` restriction preventing past date selection.
  - Native `TimePickerDialog` restricting time slots to barbershop operating hours (8:00 AM to 8:00 PM).
  - Past date/time validation preventing booking for elapsed times today.
  - Double-booking prevention prohibiting scheduling overlapping appointments at the same date and time.
- **Confirmation Dialogs**: Integrated `AlertDialog` prompts to confirm Update and Delete operations before persisting changes.
- **Code & UI Localization**: Ensured 100% English language compliance for all classes, variables, methods, XML layout IDs, strings, Toast notifications, and AlertDialog messages.

## Completed Functionalities

- [x] **Native SQLite Persistence**: Local SQLite storage using `SQLiteOpenHelper` and `IAppointmentRepository`.
- [x] **Complete CRUD Activity**: Register, search, edit, update, and remove appointments in `RegisterAppointmentActivity`.
- [x] **Sequential Ticket IDs**: Numeric ticket IDs (1, 2, 3...) for easy search and tracking.
- [x] **Dynamic Agenda View**: Dynamic `ListView` in `AgendaActivity` fetching live appointment data from SQLite.
- [x] **Dynamic Home Dashboard**: Live appointment counter, next appointment preview, current date, and smart greeting in `MainActivity`.
- [x] **Date & Time Pickers**: Interactive `DatePickerDialog` and `TimePickerDialog` with past date/time and business hour validations.
- [x] **Double Booking Prevention**: Validation preventing scheduling conflicting appointments at the same date and time.
- [x] **Confirmation Dialogs**: Confirmation dialogs (`AlertDialog`) for Update and Delete actions.
- [x] **Main Navigation**: Navigation between Home (`MainActivity`), Agenda (`AgendaActivity`), Register (`RegisterAppointmentActivity`), Detail (`AppointmentDetailActivity`), and Location (`LocationActivity`).
- [x] **Location View**: Display barbershop address and location information (`LocationActivity`).

## Pending Functionalities

- [ ] **Camera / Gallery Integration**: Attach reference haircut photos directly from device camera or gallery.
- [ ] **Advanced Agenda Filters**: Filter appointments by date range, barber, service type, and status.
- [ ] **Push Notifications / Reminders**: Automated reminders for upcoming client appointments.

## Demo Video

[Watch Demo Video](https://drive.google.com/file/d/1Q3kyYmFoaxfDQuKZ1v8NLJe13EcfG1bR/view?usp=sharing)

## Mockups

Below are the visual designs proposed for the application:

![Mockups CitaFácil](mockups-citafacil.png)

> Note: Addresses and location coordinates shown in mockups are illustrative.

## Technologies Used

- Android Studio
- Kotlin
- Android SDK Native SQLite (`SQLiteOpenHelper`)
- Git & GitHub
