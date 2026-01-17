# BPARK – Parking Management System (Client/Server)

BPARK is a desktop **JavaFX** application for managing parking operations.

This repository contains **two separate Maven projects**:

- **server-bpark** – JavaFX-based server UI + backend server logic (OCSF) + **MySQL** + optional **email notifications**.
- **client-bpark** – JavaFX desktop client.

The client and server communicate over TCP. Running the server and client on **two different computers on the same Wi‑Fi/LAN** is supported.

---

## Tech Stack

- **Java**: JDK 21
- **UI**: JavaFX
- **Build**: Maven (multi-module / parent POM)
- **Database**: MySQL
- **Networking**: OCSF (Object Client Server Framework)
- **Email (optional)**: JavaMail (javax.mail)

---

## Repository Structure

```
.
├─ pom.xml                     # parent POM (must be exactly named: pom.xml)
├─ server-bpark/
│  ├─ pom.xml
│  └─ src/
│     └─ main/
│        ├─ java/
│        └─ resources/
└─ client-bpark/
   ├─ pom.xml
   └─ src/
      └─ main/
         ├─ java/
         └─ resources/
```

> Important: the **parent POM** must be in the repo root and the file name must be exactly `pom.xml` (no extra characters / hidden RTL marks), otherwise Maven will not inherit versions and dependencies.

---

## Prerequisites

1. **JDK 21** installed.
2. **Maven** available (or use the Maven integration in Eclipse).
3. **MySQL Server** installed and running.
4. (Optional) **Gmail App Password** if you enable email sending.

---

## Configuration

### 1) Database (required)

The server reads DB connection details from:

- `server-bpark/src/main/resources/db.properties`

Recommended approach (so you don’t commit secrets):

- Commit an example file: `db.properties.example`
- Keep the real `db.properties` **ignored by Git**

Example `db.properties`:

```properties
# server-bpark/src/main/resources/db.properties

db.host=localhost
# db.port is optional; if omitted, MySQL default (3306) is used
# db.port=3306

db.name=bpark_new

db.user=YOUR_DB_USER
# Never commit real passwords

db.password=YOUR_DB_PASSWORD
```

### 2) Email (optional)

The server reads email settings from:

- `server-bpark/src/main/resources/email.properties`

If email is not required for the checker, the simplest is to keep it disabled:

```properties
mail.enabled=false
```

If you want to enable it:

```properties
# server-bpark/src/main/resources/email.properties

mail.enabled=true
mail.user=YOUR_GMAIL_ADDRESS
mail.appPassword=YOUR_GMAIL_APP_PASSWORD
```

Notes:
- With Gmail, you typically need **2‑Step Verification** and an **App Password** (not your regular Gmail password).
- If `mail.enabled=false`, the system should run without sending emails.

---

## Database Schema (high-level)

The exact DDL (CREATE TABLE …) depends on the SQL dump you imported, but the server code uses (at least) these tables:

- `users` – application users and roles.
- `ParkingInfo` / `parkinginfo` – parking lot/site information and parameters.
- `ParkingSpot` / `parkingspot` – parking spots and their current status.
- `Reservations` / `reservations` – reservations, schedules, and related metadata.
- `reports` – report data (used by reporting features).

> MySQL on Windows is usually case-insensitive for table names, but on Linux it can be case-sensitive. To avoid issues in different environments, keep table naming consistent in your SQL dump.

---

## Running the System

There are two common ways to run a Maven + JavaFX project. Choose what fits your workflow.

### Option A (recommended): Run via Maven (no manual VM args)

From the repo root:

**Run server**

```bash
mvn -pl server-bpark clean javafx:run
```

**Run client**

```bash
mvn -pl client-bpark clean javafx:run
```

If Maven complains about the main class, make sure each module’s `pom.xml` has the correct JavaFX main class configured.

### Option B: Run from IDE (Eclipse)

1. Import the repo root as Maven projects:
   - `File -> Import -> Maven -> Existing Maven Projects`
   - Select the folder that contains the root `pom.xml`.
2. Make sure Eclipse is using **JDK 21** for the project.
3. Run the server/client:
   - Prefer running the `javafx:run` Maven goal (Run As -> Maven build…), or
   - If you run a main class directly, you must ensure JavaFX is on the module path (Maven is easier).

Trade-offs:
- Maven run is the most reproducible (same on any machine).
- IDE run is convenient for debugging, but can reintroduce “VM arguments / module-path” issues.

---

## Running on Two Computers (same Wi‑Fi/LAN)

Yes, the system can run across two computers on the same Wi‑Fi/LAN.

Checklist:

1. Start the **server** on PC #1.
2. Find PC #1 local IP address (example: `192.168.1.50`).
3. In the **client** (PC #2), set the server IP to that address (the client code currently uses a hardcoded `serverIP` string).
4. Make sure:
   - The server port (default **5555**) is open in the firewall.
   - Both machines are on the same network.

---

## Troubleshooting

### “Module javafx.controls not found” / “NoClassDefFoundError: javafx/application/Application”

You are running JavaFX without JavaFX on the class/module path.

Fix:
- Run with Maven: `mvn -pl <module> javafx:run`
- Or configure the IDE to use the JavaFX libs (Maven is preferred).

### Dependencies are missing / versions are missing

Most common causes:
- The parent POM is not being found.
- The root POM file name is not exactly `pom.xml`.

Fix:
- Ensure repo root contains `pom.xml`.
- In Eclipse: right-click project -> Maven -> Update Project.

### EmailService compile errors (javax.mail.* missing)

Fix:
- Ensure the server module has the JavaMail dependency (Maven should download it).
- Then refresh Maven project.

---

## What to Commit vs. Ignore

Recommended (clean + safe):

- Commit:
  - Source code
  - `pom.xml` files
  - `db.properties.example`, `email.properties.example`
- Ignore:
  - `db.properties`, `email.properties` (contain secrets)
  - `target/`
  - IDE files (`.classpath`, `.project`, `.settings/`) unless your course explicitly requires them

A ready-to-use `.gitignore` is included at the repo root.

