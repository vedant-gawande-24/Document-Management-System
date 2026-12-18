# DOCMANAGER — Document Management System (JV-EN-005)

Enterprise Document Management System built for the **Data Alcott Systems** Java Full Stack Internship (**Task ID: `JV-EN-005`**, Student Code: `DAS-JV-EN-005`).

Official Task Link: https://www.freeinternships.in/java-full-stack-internship/free-internship-java-full-stack-document-management-system-jv-en-005.php

## Technology Stack
- **Backend:** Java 21, Spring Boot 3.4.2, Spring MVC, Spring Data JPA / Hibernate
- **Security:** Spring Security 6, BCrypt password hashing, `ADMIN` / `EDITOR` / `VIEWER` RBAC, gitignored `.env` credential isolation
- **Database:** MySQL 8.0 (`dms_db`, 12 normalized tables via `dms_db.sql`), H2 for JUnit 5 tests
- **Frontend:** Thymeleaf, Responsive CSS3, Vanilla JavaScript
- **PDF & Mail:** iText PDF 5.5.13.3 (Audit Trail PDF export), Spring Mail + Mailpit
- **Build & DevOps:** Maven, Docker, Docker Compose

## Quick Start (Local Development)
1. Copy `.env.example` to `.env` (never commit `.env`):
   ```bash
   cp .env.example .env
   ```
   *(Optional: change `SERVER_PORT=8080` or `MYSQL_HOST_PORT=3307` in `.env` if needed.)*
2. Start MySQL 8 and Mailpit via Docker Compose:
   ```bash
   docker compose up -d
   ```
3. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
4. Open `http://localhost:8091` in your browser.

## Seeded Demo Accounts
| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@docmanager.local` | `admin123` |
| **Editor** | `editor@docmanager.local` | `editor123` |
| **Viewer** | `viewer@docmanager.local` | `viewer123` |

## Running Tests
```bash
mvn test
```

## Key Features
- **Non-Destructive Version Control:** Upload new versions with change notes, compare any two versions side-by-side with SHA-256 checksums, and roll back to any prior version while recording the rollback as a new current version.
- **Granular Access Control & External Sharing:** Role-based access plus per-document `READ` / `WRITE` / `ADMIN` grants and expiring external share links (`/shared/{token}`).
- **Compliance Audit Trail:** Logs uploads, views, downloads, metadata edits, version changes, rollbacks, permission changes, approvals, and external shares, with one-click iText PDF export.
