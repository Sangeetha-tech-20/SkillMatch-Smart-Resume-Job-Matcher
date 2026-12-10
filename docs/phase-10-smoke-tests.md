# Phase 10: End-to-End Smoke Checks

## Environment

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:5173` or `http://127.0.0.1:5173`
- MySQL: local `MySQL80` service

## Verified

- [x] Backend health endpoint returns HTTP 200 at `/api/health`.
- [x] Frontend landing page renders with title `SkillMatch`.
- [x] Frontend login route renders.
- [x] Login request reaches Spring Boot; invalid credentials produce HTTP 401 and the UI displays `Invalid email or password`.
- [x] Protected dashboard endpoint rejects a request without a JWT (HTTP 401).
- [x] `http://localhost:5173` is accepted by the current backend CORS configuration.
- [x] CORS regression test confirms both `localhost:5173` and `127.0.0.1:5173` are configured as allowed origins.
- [x] Automated API flow covers registration/login, PDF upload/extraction, matching, analysis history, dashboard statistics, unauthenticated rejection, and cross-user isolation.
- [x] Java 25 backend test suite passes (12 tests, 0 failures, 0 errors).
- [x] React production build succeeds.

## Follow-up After Backend Restart

The default CORS allowlist now includes both `localhost` and `127.0.0.1` for Vite. Restart Spring Boot before checking this change in the running process.

- [ ] Verify login preflight from `http://127.0.0.1:5173` returns CORS headers.
- [ ] In the browser, register/sign in with a real local account and exercise upload, analysis, dashboard, history, and profile pages end to end.
- [ ] Verify loopback CORS from `127.0.0.1:5173` after restarting Spring Boot.
- [ ] Run the API collection in Postman against the local MySQL-backed server.

## Manual Test Flow

1. Start MySQL and backend with `DB_PASSWORD` set in the same terminal.
2. Start the frontend with `npm run dev` from `frontend/`.
3. Register or sign in, upload a PDF, submit a job description, and inspect its report. The API workflow is covered by the H2 integration test; this step checks the browser experience against MySQL.
4. Check dashboard metrics and history, then edit profile settings.
5. Repeat selected API calls from Postman using the returned Bearer token.
