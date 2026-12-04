# Barangay Document Appointment System

**OOP101 - Object-Oriented Programming | Batangas State University, College of Informatics and Computing Sciences**

A console-based Java application that lets residents book an appointment for barangay documents
(Barangay Clearance, Certificate of Indigency, Certificate of Residency) and lets barangay staff
manage the appointments, so residents no longer have to line up without a schedule.

## Team

**Team 6 - ASK'semble** (Section IT-2112)

| No. | SR Code | Name | GitHub Username |
| --- | --- | --- | --- |
| 1 | 25-03909 | Magtibay, Shien Lendzell E. | Shien-Magtibay |
| 2 | 25-05366 | Perez, Ariel C. | perezariel120032-beep |
| 3 | 25-06663 | Perez, Mark Keano N. | markkeano6-droid |

## Features

All menus use plain numbered choices (`Choose: `).

**Resident Menu**
1. View Documents, Requirements, & Fees
2. Book a new appointment
3. Manage my appointments: 1 Track, 2 Reschedule, 3 Cancel (by reference number)
0. Log out

- Register and log in (Resident ID such as `R001` + password)
- Booking: choose a document, a date, then **Morning (8:00 - 11:00 am)** or **Afternoon (12:00 - 6:00 pm)**; you receive a short reference number such as `A001`
- Only **one week of dates** is shown, **Monday to Friday** only
- Each time slot (Morning or Afternoon of a date) has 5 places, shown as the places left (for example `3 slots`). Full slots and slots that already started are hidden
- One resident can hold at most **2 appointments in the same time slot**. Each one takes a place, so two bookings in the Morning leave `3 slots` for everyone else (the two must be for different documents)
- Booking, rescheduling and cancelling re-check the slot at that moment (full, already started, more than 2 for the same person)
- Reschedule or cancel only Pending appointments, before the appointment date

**Barangay Staff Menu**
1. Today's Appointment Queue
2. All Appointments (both screens: 1 Search, 2 Update status)
3. Reports and Summary (daily and monthly)
0. Log out

- Status choices for staff: **1. Ready for Pickup, 2. Claimed, 3. Cancelled** (new appointments start as Pending)
- Claimed and Cancelled appointments cannot be changed again. Cancelling frees the slot
- Senior citizens / PWD are flagged as priority in the lists

**Data saving:** all data is saved to `data/barangay_data.ser` after every change and loaded on start-up. If a save file cannot be read, it is kept as `.bak` and the program starts with fresh data.

## How to run

Requires **JDK 11 or newer**.

```bash
# from the project folder
javac -d out src/*.java
java -cp out Main
```

Default staff account: **ID `A001` / password `admin123`**

Residents register themselves from the Resident menu and receive an ID such as `R001`.

## OOP concepts used

| Concept | Where |
| --- | --- |
| Classes and Objects | `Resident`, `Appointment`, `TimeSlot`, `Document`, `AppointmentManager`, ... |
| Methods | `bookAppointment()`, `cancelAppointment()`, `rescheduleAppointment()`, `checkSlotAvailable()`, `updateStatus()`, `generateDailyReport()`, ... |
| Encapsulation | Private fields with getters/setters and validation (`Resident.checkContact()`, `User.checkPassword()`, ...) |
| Inheritance | `Resident`, `BarangayStaff` extend `User`; `BarangayClearance`, `CertificateOfIndigency`, `CertificateOfResidency` extend `Document` |
| Polymorphism | Overridden `getFee()`, `getRequirements()`, `getProcessingDays()`, `getRole()`, `displayMenu()` |
| Abstraction | Abstract classes `User` and `Document` |
| Exception Handling | `SlotFullException`, `SlotUnavailableException`, `DuplicateAppointmentException`, `ResidentNotFoundException`, `AppointmentNotFoundException`, plus try-catch for invalid input and file errors |
| Arrays/Data Handling | `ArrayList` for residents, staff, appointments and time slots; file I/O with serialization |

## Project structure

```
src/
  Main.java                          console menus (entry point)
  Ui.java                            shared menu look (numbered list, "Choose:")
  User.java                          abstract parent of Resident and BarangayStaff
  Resident.java
  BarangayStaff.java
  Document.java                      abstract parent of the document types
  BarangayClearance.java
  CertificateOfIndigency.java
  CertificateOfResidency.java
  TimeSlot.java
  Appointment.java
  AppointmentStatus.java             enum: Pending, Ready for Pickup, Claimed, Cancelled
  AppointmentManager.java            booking logic, slots, reports
  FileHandler.java                   save / load
  SlotFullException.java
  SlotUnavailableException.java
  DuplicateAppointmentException.java
  ResidentNotFoundException.java
  AppointmentNotFoundException.java
```

Team task assignments, development schedule and slot test cases: `docs/IMPLEMENTATION_GUIDE.md`.
Add your UML/class diagram, flowchart and screenshots in the `docs/` folder.

## Notes and limitations

- Console application only: no website, no mobile app, no SMS/email, no online payment.
- Fees, requirements and processing days are **sample values**; edit them in the three `Document` subclasses to match your barangay.
- Slots are generated for one week from today (Monday to Friday only): a Morning and an Afternoon time slot of 5 places each. Change `DAYS_AHEAD`, `SLOT_CAPACITY`, `MAX_PER_PERSON_PER_SLOT` and the `SESSION_*` arrays in `AppointmentManager`.
- Dates are shown as `MON, 30/NOV/26`. In the reports, type a day as `30/NOV/26` and a month as `NOV/26` (numbers such as `30/11/26` also work).
- A save file from an older version of this program is not compatible and is replaced by fresh data.
- Passwords are stored as plain text (acceptable for a class project, not for real use).
- The `data/` folder holds personal information and is listed in `.gitignore`, so it is not uploaded to GitHub.
