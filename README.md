# Intercity Digital Bus Ticket Management System

**Course:** Object Oriented Programming (CS2010)  
**Department:** Information Technology and Artificial Intelligence  
**Instructor:** Tessema Mengistu, Ph.D.  
**Section:** B | **Group:** 3  

---

## About the Project

The **Intercity Digital Bus Ticket Management System** is a JavaFX desktop application for intercity bus travel between towns and regions. Passengers do not need an account: they search trips by origin (`From`), destination (`To`), and travel date, book with a name and phone number, complete a simulated Telebirr payment to the bus driver's number, and get a boarding pass with a QR code.

At boarding, the driver logs in and scans or types the ticket reference to check passengers in. Administrators log in to register buses and drivers, schedule or cancel trips, and export sales reports. All payments are simulated locally in software with no real payment gateway.

---

## Problem It Solves

- Paper tickets slow down boarding and require handling cash and change.
- Paper slips can be lost, duplicated, or sold past the seat limit.
- Bus owners have no reliable record of bookings, boarded passengers, or trip revenue.

This system targets **intercity buses** rather than city taxis because intercity travel uses scheduled departures, numbered seats, advance boarding passes, and long-distance (including overnight) routes, while city taxis pick up and drop off riders continuously without seat reservations.

---

## Users and Features

| Role | Account | Features |
|---|---|---|
| **Passenger** | None | Search upcoming `SCHEDULED` trips (`From`, `To`, `Date`) in East Africa Time (`GMT+3`); book with name and phone; save boarding pass PNG with QR code; recover tickets using name, phone, and travel date |
| **Driver** | Staff login (`DRIVER`) | View trips for their assigned bus (`SCHEDULED` first, `FINISHED` last); scan/enter ticket references inside the 3-hour pre-departure check-in window; track boarded passengers; finish trips |
| **Administrator** | Staff login (`ADMIN`) | Register a bus and driver together; schedule day or overnight trips using 12-hour AM/PM selectors; cancel trips with zero tickets; view sales with a **TOTAL** row; export CSV reports to `reports/` |

**Code-enforced rules:**
- Full trips (`isFull()`) throw `BusFullException` and stop sales.
- Tickets can be checked in once (`BOARDED`); re-scanning throws `InvalidTicketException`.
- Check-in works only on `SCHEDULED` trips from 3 hours before departure until the driver finishes the trip.
- Phone and Telebirr numbers must be 10 digits starting with `09` or `07`.
- Bus codes (uppercase) and staff usernames must be unique (`DuplicateException`).
- Overlapping trips for the same bus (including overnight trips) are blocked; `CANCELLED` trips are skipped in search and overlap checks, and trips with tickets cannot be cancelled.
- Staff passwords are stored as SHA-256 hex hashes (`PasswordUtil`), never plain text.

---

## Tools and Technology

| Purpose | Tool & Version (`pom.xml`) |
|---|---|
| Language | Java 17 (`maven.compiler.release` `17`) |
| User Interface | JavaFX 21 (`javafx-controls`, `javafx-swing` `21`) |
| Build & Plugins | Apache Maven (`compiler` `3.13.0`, `javafx-maven-plugin` `0.0.8`, `surefire` `3.2.5`) |
| QR Library | ZXing `3.5.3` (`core`, `javase`) |
| Storage | Local CSV files in `data/` and `reports/` |
| Testing | JUnit 5 (`junit-jupiter` `5.10.2`) |
| Editor & Teamwork | Visual Studio Code, Git, and GitHub |

---

## OOP Design

- **Abstract `User`:** Holds `username`, `passwordHash`, `name`, `phone`, and `abstract getRole()`. `Administrator` and `Driver` extend it (`Driver` adds `telebirrNumber` and `busCode`).
- **`PaymentMethod` Interface:** Defines `pay(...)` and `getTransactionId()`, implemented by `TelebirrPayment`.
- **`Bus` vs. `Trip`:** `Bus` models a vehicle (`code`, `plate`, `capacity`, `driverUsername`); `Trip` models a scheduled departure (`id`, route, `LocalDate`, `LocalTime` departure/arrival, `arrivesNextDay`, `fare`, `status`, `Seat[]`, `HashMap<String, Ticket>`). Seat `n` sits at `seats[n - 1]`.
- **Custom Exceptions:** `BusFullException`, `InvalidTicketException`, `InvalidInputException`, `DuplicateException`.
- **Collections, File I/O & Encapsulation:** `HashMap` indexes buses, users, trips, and tickets; `ArrayList` stores sorted lists. `FileManager` and `ReportGenerator` handle CSV I/O. Fields are `private` with `public` getters.

---

## Project Structure

```text
digital-bus-ticket/
├── data/                    # Runtime CSV files (gitignored except .gitkeep)
├── docs/                    # Project documentation (test_plan.md)
├── reports/                 # Exported CSV reports (gitignored except .gitkeep)
├── src/
│   ├── main/
│   │   ├── java/busticket/
│   │   │   ├── exceptions/  # Custom exception classes
│   │   │   ├── model/       # User, Administrator, Driver, Bus, Seat, Ticket, Trip
│   │   │   ├── payment/     # PaymentMethod, TelebirrPayment
│   │   │   ├── ui/          # App and JavaFX screens
│   │   │   └── util/        # FileManager, PasswordUtil, QrUtil, ReportGenerator, SampleData, TicketFinder, TimeFormat
│   │   └── resources/       # style.css
│   └── test/java/busticket/ # JUnit 5 test classes
├── .gitignore
└── pom.xml
```

---

## How to Run

### Prerequisites
- **JDK 17 or newer** (`java -version`)
- **Apache Maven 3.8 or newer** (`mvn -version`)

Maven downloads JavaFX 21, ZXing, and JUnit 5 automatically on the first run, so no libraries need to be installed manually.

### Commands (Run from Project Root)
Run these in the folder containing `pom.xml`:

- **Run app:** `mvn javafx:run` (runs `busticket.ui.App` configured in `pom.xml`)
- **Run tests:** `mvn test`
- **Compile check:** `mvn -q compile`

### Running in VS Code
Open the **Maven** panel → expand **digital-bus-ticket → Plugins → javafx** → click **javafx:run**.

### First Run Behavior
If `data/users.csv` is missing or empty, `SampleData.seedIfEmpty()` creates `data/users.csv`, `data/buses.csv`, `data/trips.csv`, and `data/tickets.csv` with 1 admin, 5 fictional drivers (`B101`–`B105`), and 6 upcoming trips (two overnight). Starter usernames and passwords are printed once in the console and saved to `data/first_run_credentials.txt` (gitignored).

### Troubleshooting

| Issue | Fix |
|---|---|
| `mvn` not recognized | Install Maven, add its `bin/` folder to `PATH`, and restart VS Code |
| Wrong Java version / `JAVA_HOME` | Point `JAVA_HOME` to JDK 17+ and check `java -version` |
| `cannot find symbol` after pull | Run `mvn -q clean compile` |
| Empty data | Run from the root folder containing `pom.xml` so `data/` resolves |
| Reset sample data | Delete `data/*.csv` and `data/first_run_credentials.txt`, then run `mvn javafx:run` |

---

## Work Division

| Member | Responsibility |
|---|---|
| Hundaol Abera | team leader and integration (`pom.xml`, `App`, `FileManager`, `SampleData`) |
| Eyuel Mamo | buses and trips (`Bus`, `Seat`, `Trip`, admin dashboard) |
| Kekeba Hachalu | payment, tickets and exceptions (`Ticket`, `PaymentMethod`, `TelebirrPayment`, `QrUtil`) |
| Risku Omer | users and driver functions (`User`, `Administrator`, `Driver`, `PasswordUtil`, driver screen) |
| Bayise Fufa | user interface (`style.css`, login, welcome, search, booking and ticket screens) |
| Firaol Addis | reports, testing and documentation (`ReportGenerator`, JUnit tests, test plan) |

---

## Team Rules

- Work in your own files and packages whenever possible.
- Run `git pull` before starting and push small commits from your own GitHub account.
- Run `mvn -q compile` before every push.
- Never commit `target/`, `data/*.csv`, `data/first_run_credentials.txt`, `reports/`, or password files.
- Use relative paths (`data/...`, `reports/...`) and agree on method names before integrating.

---

## Known Limitations

- Payment is simulated locally with no real Telebirr connection.
- Runs on a single computer using local CSV files, with no shared database or server.
- Seats remain taken until the trip finishes; there are no mid-route stop releases.
- QR check-in relies on a handheld scanner (typing + Enter) or manual entry, not a webcam.
- Staff passwords use plain SHA-256 hashing without per-user salt.

---

## Future Work

- Real Telebirr payment integration with confirmation callbacks and refunds.
- Shared server and relational database for multi-station booking.
- Mobile app and SMS ticket delivery.
- Multiple daily departures with visual seat selection and advance booking.
- Built-in camera QR scanning for drivers.
- Amharic and Afaan Oromo user interface.

**In progress:** `AdminView` currently locks trip origin to Addis Ababa, `docs/test_plan.md` still reflects version 1 rather than the version 2 `Trip` test suite, and the JavaFX UI screens do not have automated UI tests yet.
