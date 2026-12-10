# SkillMatch Postman Setup

1. Import `SkillMatch.postman_collection.json` and `local.postman_environment.example.json` into Postman.
2. Select the `SkillMatch Local` environment.
3. Set `email` and `password` to a throwaway local test account. Use a valid password (8-72 characters with uppercase, lowercase, and a digit).
4. Start MySQL and the Spring Boot backend, then run `Health / Health check`.
5. Run `Authentication / Register` for a new email, or `Authentication / Login` for an existing account. The test script stores the returned JWT in the active environment's `token` variable for bearer-authenticated requests.
6. Run `Resumes / Upload PDF resume` and select a text-based PDF. The returned resume ID is stored automatically.
7. Run `Analysis and jobs / Analyze job description`; its response stores the analysis ID.
8. Use the `Dashboard and profile` requests and `Security checks / Dashboard without token` to verify account data and authentication.

The local environment is intentionally exported with empty credential/token values. Never commit real passwords, JWTs, uploaded resumes, or a populated Postman environment. Upload, analysis, profile, and delete requests use the account in the selected environment.
