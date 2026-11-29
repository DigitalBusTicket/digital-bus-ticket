# Automated Toll Collection System

An object-oriented **Java** toll collection system designed to replace manual cashiers with camera-based license plate recognition, vehicle classification, and prepaid **Telebirr-funded** accounts. Registered vehicles with a matching class and sufficient balance pass through the gate without stopping, while unregistered or low-balance vehicles pay via a QR code on the gate screen or are routed to a side lane.

> **Prototype Note:** In the current prototype, live camera feeds are simulated using saved car photos, the physical barrier is represented by an on-screen gate, and Telebirr transactions are handled by a mock payment service.

## How It Works

1. **Register & Top Up:** Drivers register their vehicle (plate number, vehicle class, and license) in the mobile app and top up their prepaid balance via Telebirr.
2. **Detect & Classify:** At the gate, the camera reads the license plate and classifies the vehicle.
3. **Automatic Deduction:** If the plate is registered, the detected class matches, and the balance covers the toll, the fee is deducted automatically and the barrier opens.
4. **QR Fallback & Violations:** Unregistered or underfunded vehicles are shown the fee and a unique QR code on the gate display to pay within a countdown. Unpaid or mismatched vehicles are directed to a side lane and logged as violations with a captured image.

---

## Features

### Driver Mobile App
- User sign-up and vehicle/license registration (plate, class, driving license)
- Prepaid account top-up via Telebirr
- Balance tracking, trip history, and low-balance alerts
- *Planned:* Multiple vehicles per account, fines view, Amharic and Afaan Oromoo support

### Gate & Camera Detection
- Automatic license plate reading and vehicle classification
- Non-stop automatic toll deduction and barrier control
- QR code payment fallback for unregistered or insufficient-balance vehicles
- Side-lane flagging and image capture saved for every passage
- *Planned:* Offline mode

### Gate Display UI
- Real-time display of detected plate, vehicle class, and toll amount
- Unique QR code generation with payment countdown timer
- Status messages in **Amharic** and **English**

### Central Server & Payment
- Account, balance, and fee schedule management
- Permanent transaction and violation records
- Telebirr top-up and QR payment confirmation (mock service in prototype)
- Secure role-based API access
- *Planned:* SMS or push notifications

### Admin Dashboard
- Role-based login for **Administrators** and **Side-Lane Staff**
- Revenue reports and fee management with change history
- Violation list with captured images, reasons, and side-lane resolution
- *Planned:* Live lane view, interactive charts, PDF export

---

## Tools & Tech Stack

All components are built in **Java** using object-oriented design.

| Area | Tools & Technologies | Purpose |
|------|----------------------|---------|
| **General / Team** | Java (JDK 17+), Git & GitHub, Maven or Gradle, IntelliJ IDEA | Core language, version control, builds, IDE |
| **Driver Mobile App** | Android Studio, Retrofit | Java Android client communicating with the server |
| **Server & Database** | Spring Boot, Spring Security + JWT, MySQL | REST API, authentication, persistent data storage |
| **Camera Detection** | OpenCV, YOLO model, Tesseract (`Tess4J`) | Vehicle detection, classification, and OCR plate reading |
| **Gate Display UI** | JavaFX, ZXing | Driver-facing gate screen and unique QR code generation |
| **Admin Dashboard** | JavaFX, JavaFX Charts | Desktop dashboard for reports, fees, and violations |
| **Payment (Demo)** | Mock Telebirr Service | Simulates Telebirr top-up and QR payment confirmations |
| **Testing** | JUnit, Postman | Unit testing deduction logic and verifying API responses |

---

## Team Roles & Involvement

Java team project (**6 members**).

| Member | Role | Key Responsibilities & Involvement |
|--------|------|------------------------------------|
| TBD | **Driver Mobile App** | Build the Android app (Java, Retrofit) for driver sign-up, vehicle/license registration, Telebirr top-ups, trip history, and low-balance alerts. |
| TBD | **Gate Display UI & QR Payment** | Develop the JavaFX gate screen displaying vehicle info, toll fee, countdown timer, bilingual (Amharic/English) status messages, and ZXing QR codes. |
| TBD | **Camera Detection** | Implement vehicle detection, vehicle classification, and license plate recognition using OpenCV, YOLO, and Tesseract (`Tess4J`). |
| TBD | **Server, Database & Auto-Deduction** | Build the Spring Boot backend, Spring Security + JWT auth, MySQL schema, fee schedules, automatic deduction logic, and transaction logging. |
| TBD | **Admin Dashboard & Violation Handling** | Build the JavaFX admin/staff dashboard for revenue reports, fee management, violation logs with saved images, and side-lane resolution. |
| TBD | **Telebirr Mock, Integration & Docs** | Implement the mock Telebirr service, coordinate end-to-end integration across modules, run JUnit/Postman tests, and maintain documentation. |
