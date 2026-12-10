# SkillMatch

SkillMatch compares a resume PDF with a job description, identifies matching and missing skills, calculates a skill compatibility score, and stores the analysis for the signed-in user.

## Stack

- Frontend: React, JavaScript, Vite, React Router, Axios
- Backend: Java 25, Spring Boot 3.5, Spring Web, Spring Security, Spring Data JPA, Bean Validation
- Database: MySQL
- PDF processing: Apache PDFBox
- Tests: JUnit, Mockito, H2 test profile, MockMvc

## Prerequisites

- JDK 25
- Maven 3.9+
- Node.js 20.19+ or 22.12+
- MySQL 8+
- Postman (optional, for manual API testing)

## Run Locally

Start the MySQL service, then open a terminal in `backend` and set local configuration in that terminal. Do not place real credentials in tracked files:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-local-mysql-password"
$env:JWT_SECRET="use-a-random-secret-of-at-least-32-characters"
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. Verify it at `http://localhost:8080/api/health`.

In another terminal:

```powershell
Set-Location frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Configure a different API origin with the frontend-only `VITE_API_URL` environment variable when needed. The backend's default CORS allowlist supports localhost and 127.0.0.1 on Vite and port 3000.

## Tests

Run all backend unit and integration tests using the isolated H2 database:

```powershell
Set-Location backend
mvn test
```

Build the frontend:

```powershell
Set-Location frontend
npm run build
```

## Postman

Import `postman/SkillMatch.postman_collection.json` and `postman/local.postman_environment.example.json`. Select the `SkillMatch Local` environment and enter throwaway test credentials there. The collection stores the JWT after registration/login and captures resume/analysis IDs from responses. See `postman/README.md` for the request sequence.

Never commit populated Postman environments, passwords, JWTs, uploaded resumes, `.env` files, or application logs. The editable `postman/local.postman_environment.json` is ignored by Git.

## Current Scope

Implemented APIs include authentication, resume upload and PDF extraction, job matching, analysis history, dashboard statistics, and profile management. Frontend routes include landing, login/register, dashboard, resume upload, job analysis, results, history, and profile.

The compatibility percentage is based on detected skills; it is not an official ATS score or hiring decision.
