# MyOrganizer

Family organizer: notes, shopping list and events that all family members can view and add from their phones.
It is also a practice project and a future portfolio piece.

## How to work with me

- I write most of the code. Give me small tasks with example code, explain it, and review what I write.
- Do not edit project files unless I ask.
- When I report an error, suggest the likely cause and fix first. Do not run tests before that.
- Prefer plain for loops over streams, unless streams have a real technical or performance advantage.
- Keep replies brief and focus on the most important issues.

## Tech

- Java 25, Spring Boot 4, Gradle, IntelliJ IDEA
- Build and test: `./gradlew build` (Windows: `.\gradlew.bat build`)
- Run: `main.Main` in the `web` module, or `./gradlew :web:bootRun`
- Needs the environment variable `SPREADSHEET_ID`
- Swagger: http://localhost:8080/swagger-ui.html

## Modules

- `domain`: entities, no Spring
- `application`: repository interfaces and use cases, depends on `domain`
- `infrastructure`: Google Sheets storage
- `web`: REST API and the only runnable module

## Architecture

- Data is stored in Google Sheets, so the family can also view and edit it on a computer
- Google login uses Application Default Credentials for the `organizer-app` service account. No key files!
- People edit the sheet by hand, so never trust a cell: use a safe default and log a warning

Planned, can still change:

- API on Cloud Run
- Firebase Authentication with Google sign-in
- Push notifications through Firebase Cloud Messaging
- Android app in Java, with Room for offline use

## Roadmap

- [x] Project structure and `.gitignore`
- [x] Notes API: create, read, update, delete
- [x] Google Sheets storage
- [x] First unit tests
- [ ] **Next:** automatic builds on GitHub
- [ ] Login and family members
- [ ] Deploy to Cloud Run
- [ ] Android app: notes only, end to end
- [ ] Shopping list
- [ ] Events and notifications
