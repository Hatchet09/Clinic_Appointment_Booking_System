# Clinic Appointment Booking System

![Java](https://img.shields.io/badge/Java-25-orange) ![JavaFX](https://img.shields.io/badge/JavaFX-21.0.5-blue) ![Maven](https://img.shields.io/badge/Build-Maven-C71A36)

A JavaFX desktop application that connects patients, doctors and administrators through a shared appointment scheduling system. Built as a collaborative software development project, it combines role-based navigation, appointment management and persistent file storage in one application.

**The standout feature:** appointment availability updates according to the selected doctor and date, preventing patients from booking a time that is already reserved.

[Features](#features) · [Booking demonstration](#appointment-booking-and-conflict-prevention) · [Screenshots](#application-tour) · [Setup](#getting-started) · [Architecture](#project-structure) · [Testing](#testing-and-development)

## Contributors

By: [Jack Hatch](https://github.com/Hatchet09), [Truman Lopes](https://github.com/ZendorTheLegend), [Joey Peacock](https://github.com/joeypeacock), [Lucas Hoogstra](https://github.com/LucasH-uwin) 
(Group 4)

## Features

| Patient | Doctor | Administrator |
| --- | --- | --- |
| Browse doctors by specialty | View daily appointments | Register patient and doctor accounts |
| Select available dates and times | View weekly schedules | Assign doctor specialties |
| Book and cancel appointments | Inspect selected patient details | View schedules by doctor and date |
| View upcoming and past appointments | Navigate using a date picker | Edit or delete appointments |
| Update username and password | Log out | Log out |

## Appointment booking and conflict prevention

The booking workflow does more than display a static list of appointment times. It reads existing reservations and removes occupied slots for the selected doctor on the selected date.

1. The patient selects a medical specialty and doctor.
2. The patient chooses an appointment date using the calendar.
3. The application loads the standard half-hour slots and filters out existing bookings.
4. The patient selects an available time and confirms.
5. The booking is checked again before being written to the shared appointment file.
6. The patient dashboard displays the new appointment; doctor and admin schedules can read the same record.

| Select a doctor | Select an available time |
| :---: | :---: |
| <img src="docs/screenshots/doctor-selection.png" width="340" alt="Doctor selection"> | <img src="docs/screenshots/available-times.png" width="340" alt="Filtered appointment times with occupied slots omitted"> |

The time-selection screenshot shows a gap between 11:00am and 12:30pm: 11:30am and 12:00pm are not displayed. The implementation filters times using the doctor ID and selected date. The screenshot alone does not identify the selected doctor or establish which reservations caused the gap.

### How the safeguard works

In `PatientView.java`, the list is refreshed whenever the date changes:

```java
appointments.getItems().setAll(times);
if (date != null) {
    appointments.getItems().removeAll(bookedTimes(Path, docId, date));
}
```

Before saving, `bookAppointment()` checks availability again:

```java
if (bookedTimes(Path, doctorId, date).contains(time)) {
    return false;
}
```

This provides two layers of conflict prevention in the patient booking workflow: filtering the interface and validating the reservation before saving. It is not a transactional guarantee for concurrent application instances.

### Successful booking

<img src="docs/screenshots/booking-result.png" width="480" alt="Patient dashboard showing a newly added December 2 appointment at 11:30am">

The patient dashboard shows a new appointment on December 2, 2026 at 11:30am with Dr. Dan Dorn, alongside the existing appointments.

## Application tour

### 1. Role-based login

Users select Patient, Doctor or Admin and enter their account credentials. The application routes successful logins to the corresponding dashboard.

<img src="docs/screenshots/login.png" width="440" alt="Login screen with three account roles">

### 2. Patient dashboard

Patients can review upcoming and past appointments, start a booking, cancel a selected reservation and manage their profile.

<img src="docs/screenshots/patient-dashboard.png" width="440" alt="Patient dashboard">

<details>
<summary>More patient screens: specialties, calendar, cancellation and profile</summary>

| Specialty selection | Appointment calendar |
| :---: | :---: |
| <img src="docs/screenshots/specialty-selection.png" width="320" alt="Specialty dropdown"> | <img src="docs/screenshots/booking-calendar.png" width="320" alt="Booking calendar"> |
| **Cancellation confirmation** | **Profile editing** |
| <img src="docs/screenshots/patient-cancel.png" width="320" alt="Cancellation confirmation dialog"> | <img src="docs/screenshots/patient-profile.png" width="320" alt="Profile editing form"> |

</details>

### 3. Doctor dashboard

Doctors can retrieve daily or Monday-to-Sunday weekly schedules and inspect patient information associated with a selected appointment.

<img src="docs/screenshots/doctor-schedule.png" width="760" alt="Doctor daily schedule showing two appointments">

<img src="docs/screenshots/patient-details.png" width="760" alt="Patient information dialog on the doctor dashboard">

<details>
<summary>Doctor dashboard and calendar navigation</summary>

<img src="docs/screenshots/doctor-dashboard.png" width="600" alt="Doctor dashboard on initial login">

<img src="docs/screenshots/doctor-calendar.png" width="600" alt="Doctor date picker">

</details>

### 4. Administrator dashboard

Administrators can register accounts, assign specialties to doctors and manage appointment records through the schedule view.

| Account registration | Appointment management |
| :---: | :---: |
| <img src="docs/screenshots/admin-register.png" width="380" alt="Admin registration form"> | <img src="docs/screenshots/admin-schedule.png" width="380" alt="Admin schedule with edit and delete controls"> |

<details>
<summary>More admin screens: specialty assignment, navigation and appointment editing</summary>

<img src="docs/screenshots/admin-specialty.png" width="500" alt="Doctor specialty assignment">

<img src="docs/screenshots/admin-navigation.png" width="500" alt="Switching between registration and scheduling">

<img src="docs/screenshots/admin-edit.png" width="500" alt="Appointment editing form">

</details>

### Shared appointment data

The patient, doctor and administrator screenshots show the same two December 1 appointments at 10:00am and 12:00pm. Each role presents the shared records differently, demonstrating integration across the application rather than three independent interfaces.

## Getting started

### Requirements

- JDK 25 (keep the team's configured Java version)
- Apache Maven, or Eclipse with Maven integration
- A graphical desktop environment

JavaFX 21.0.5 is managed by Maven; a separate manually configured JavaFX SDK is not required for the Maven launch.

### Run from a terminal

Open a terminal in the repository root (the directory containing `pom.xml` and `data/`).

```bash
java -version
mvn -version
mvn clean javafx:run
```

Confirm that Maven is using JDK 25. The first launch may download dependencies.

### Run in Eclipse

1. Extract or clone the repository.
2. Select **File > Import > Maven > Existing Maven Projects**.
3. Browse to the repository root and select `pom.xml`.
4. Click **Finish** and allow Maven to resolve dependencies.
5. Right-click the project and select **Run As > Maven build...**.
6. Enter `clean javafx:run` in Goals and click **Run**.

Use the project root as the working directory so that the relative `data/` path resolves correctly. If the compiler reports an unsupported release, check the JDK configured for Maven and Eclipse.

### macOS compatibility

The macOS compatibility revision replaces Windows-specific appointment file paths in `AdminView.java` and removes a machine-specific JavaFX library reference from `.classpath`. The original Java 25 and JavaFX versions are retained. The screenshots in this README were captured during macOS testing.

## Project structure

```text
Clinic_Appointment_Booking_System/
├── pom.xml
├── README.md
├── data/
│   ├── adminDetails.txt
│   ├── doctorDetails.txt
│   ├── patientDetails.txt
│   └── appointments.txt
├── src/main/
│   ├── java/
│   │   ├── Main.java
│   │   ├── PatientView.java
│   │   ├── DoctorDashboard.java
│   │   ├── AdminView.java
│   │   ├── Patient.java
│   │   ├── Doctor.java
│   │   ├── Admin.java
│   │   └── Appointment.java
│   └── resources/
│       └── application.css
└── docs/screenshots/
```

The tree highlights the active Maven sources and documentation rather than duplicate or generated files.

| Component | Responsibility |
| --- | --- |
| `Main.java` | Application entry point, login and role routing |
| `PatientView.java` | Booking, availability checks, appointment history, cancellation and profile updates |
| `DoctorDashboard.java` | Daily and weekly schedules and patient details |
| `AdminView.java` | Registration and appointment administration |
| Model classes | Patient, doctor, administrator and appointment representations |
| `data/` | Persistent tab-separated text records |

Appointment records use the following field order: `doctorId`, `patientId`, `date`, `time`. All three roles access shared local data.

## Testing and development

The project uses Maven dependency management, separate role-specific classes, Git collaboration and pull requests. The macOS revision focuses on portability without changing the team's Java version or rewriting existing features.

| Scenario | Evidence / status |
| --- | --- |
| Application launch and role selection | Demonstrated on macOS |
| Patient, doctor and admin login | Dashboards shown |
| Patient booking | New appointment visible in dashboard |
| Occupied-slot filtering | Code inspected; filtered time list shown |
| Doctor daily schedule and patient details | Demonstrated |
| Doctor weekly schedule | Implemented; not separately demonstrated here |
| Admin schedule and edit screen | Demonstrated; saving/deletion not established by screenshots |
| Cancellation and profile editing | Screens shown; persistence not established by screenshots |
| Account registration | Form shown; successful registration not established by screenshots |

For a repeatable conflict-prevention test, book a slot using a test patient, return to the same doctor and date, and verify that the booked time is absent. Cancel the test reservation and verify that the slot returns. Check the doctor and admin schedules as well.

## Scope and future improvements

This is an educational desktop prototype, not a production medical records system. Local text files and the current credential handling are not suitable for real patient information. Future improvements could include password hashing, a database with transactional booking constraints, stronger input validation, automated integration tests and consistent interface styling.

## AI Disclosure

The AI model Claude was used to write the code for the visual positioning of elements of JavaFx in the files PatientView.java & DoctorDashboard.java in the functions dashboard() and profileScene() & create() at the end of each function to setup the positions of elements on the gridpane.

Justification: The use of AI in this segment was done because when starting out the design on this project we found that making the visual setup ourselves was time consuming and tedious as it required us repeatedly booting up the program and navigating to the given window until it reached a state we were satisfied with. Therefore, AI was used to speed up the setup of the visual design so we could spend more time refining our implementation. 

---

Developed collaboratively as a software development course project.
