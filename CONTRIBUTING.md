# Contributing to HireFlow

Thank you for your interest in contributing to HireFlow!

## Workflow
1. Fork the repository and create a feature branch from `main`:
   ```bash
   git checkout -b feat/your-feature-name
   ```
2. Follow clean code and security practices:
   - Never commit `.env` files, secrets, or uploaded user files.
   - Add Flyway SQL migrations (`V{N}__description.sql`) for any schema changes.
   - Add JUnit 5 / MockMvc tests for backend changes and Vitest tests for frontend changes.
3. Verify builds locally before opening a Pull Request:
   - Backend: `cd backend && ./mvnw clean test`
   - Frontend: `cd frontend && npm run build && npm test`
4. Use [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `test:`, `docs:`, `refactor:`).
