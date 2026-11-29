# Digital Bus Ticket Management System

**Course:** Object Oriented Programming (CS2010)
**Department:** Information Technology and Artificial Intelligence
**Instructor:** Tessema Mengistu (Ph.D.)
**Section B, Group 3**

---

## 1. About the Project

This project replaces paper bus tickets with online payment by bus code.

Each bus has a code. The passenger enters the code, sees the route, fare and free seats, and pays online (simulated, Telebirr-style). The system confirms the payment, assigns a seat and gives the passenger a ticket with a unique reference number. When all seats are taken, the bus is marked full and no more tickets are sold.

It is a desktop program written in **Java** using **Object-Oriented Programming**. It is software only: payment is simulated, and there is no GPS or special equipment.

## 2. Problem It Solves

- Paper tickets slow down boarding and need cash and change.
- Tickets can be lost, duplicated or sold beyond the seat count.
- Owners have no accurate record of seats sold or revenue per bus.

## 3. Core Features

1. **Bus registration (Admin):** add a bus with code, plate number, route, fare and seat capacity.
2. **Bus code lookup:** the passenger enters a code and sees route, fare and free seats. A wrong code gives an `InvalidBusCodeException`.
3. **Pay and get a ticket:** simulated payment, automatic seat assignment and a ticket reference. A full bus gives a `BusFullException`, so there is no overbooking.
4. **Ticket verification (Driver):** at boarding, the driver types the ticket reference. The system accepts a valid ticket and marks it as used. An unknown or already used ticket gives an `InvalidTicketException`.
5. **Trip finished (Driver):** at the final destination the driver presses "Trip finished" and the bus resets for the next trip.
6. **Reports:** tickets sold per bus, revenue and seat usage, saved to a CSV file.

**Users:** Passenger, Driver, Administrator (each has its own screen).

**Passenger journey:** buy a ticket, board, get off anywhere. No action is needed on the phone while on the bus.

## 4. Tools and Technology

| Purpose | Tool |
|---|---|
| Language | Java 17 or newer |
| Editor | Visual Studio Code with the Extension Pack for Java |
| User interface | Java Swing |
| Data storage | CSV files (no database, no server) |
| Testing | JUnit 5 |
| Teamwork | Git and GitHub |

## 5. OOP Design (Short)

- `User` is an abstract class. `Passenger`, `Driver` and `Administrator` extend it.
- `PaymentMethod` is an interface. `TelebirrPayment` implements it, so other payment types can be added later.
- Other classes: `Bus`, `Seat`, `Ticket`, `Route`.
- Custom exceptions: `BusFullException`, `InvalidBusCodeException`, `InvalidTicketException`.
- `HashMap<String, Bus>` is used for bus code lookup.
- File I/O is used for saving data and writing reports.
- Data in each class is private and accessed through methods (encapsulation).

## 6. Project Structure

```
DigitalBusTicket/
├── data/      CSV files (buses, tickets, users)
├── reports/   generated reports
├── docs/      class diagram, test plan, user manual
├── test/      JUnit tests
└── src/       Java code (model, payment, exceptions, util, gui)
```

## 7. Work Division

| # | Member | Responsibility |
|---|---|---|
| 1 | Hundaol Abera | Team leader and integration (`Main`, `FileManager`, merging the code) |
| 2 | Eyuel Mamo | Bus, Route and Seat |
| 3 | Kekeba Hachalu | Payment, Ticket and Exceptions |
| 4 | Risku Omer | Users and Driver functions (ticket verification, trip finished) |
| 5 | Bayise Fufa | GUI (all Swing panels) |
| 6 | Firaol Addis | Reports, Testing and Documentation |

## 8. How to Run

1. Install JDK 17+ and VS Code with the Extension Pack for Java.
2. Clone the repository and open the folder in VS Code.
3. Open `src/Main.java` and click **Run**.
4. Run the program from the project root folder so the `data/` and `reports/` paths work.

## 9. Team Rules

- Work only in your own files and packages when possible.
- Pull from GitHub before you start and push small changes often.
- Do not use full file paths in code. Use relative paths such as `data/buses.csv`.
- Agree on method names with your teammates before using their classes.

## 10. Known Limitations

- Payment is simulated, with no real Telebirr connection.
- Seats stay taken until the trip ends, even if a passenger gets off early.
- Passwords are stored as plain text in the CSV file.
- No GPS or live bus tracking.
- Single computer only, with no network server.