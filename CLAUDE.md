# MyOrganizer

Family organizer: notes, shopping list and events that all family members can view and add from their phones.
It is also a practice project and a future portfolio piece.

## How to work with me

- I write the code. Give me small tasks, hints and reviews, not finished features.
- Do not edit project files unless I ask.
- Start with a hint when I am stuck; show full code only when I ask.
- Keep replies brief and focus on the most important issues.

## Tech

- Java 21, Spring Boot, Gradle, IntelliJ IDEA
- Build: `./gradlew build` (Windows: `.\gradlew.bat build`)
- Run: `main.Main` in the `web` module, or `./gradlew :web:bootRun`

## Modules

- `domain`: entities, no Spring
- `application`: use cases, depends on `domain`
- `infrastructure`: database and cloud integrations (empty for now)
- `web`: REST API and the only runnable module

## Planned architecture (proposed, can still change)

- API on Cloud Run, data in Firestore
- Firebase Authentication with Google sign-in
- Push notifications through Firebase Cloud Messaging
- Android app in Java, with Room for offline use

## Roadmap

- [x] Project structure and `.gitignore`
- [ ] **Current:** Task 1, `POST /notes` and `GET /notes` with an in-memory list
- [ ] Tests and automatic builds on GitHub
- [ ] Families and members
- [ ] Login, Firestore, deploy to Cloud Run
- [ ] Android app: notes only, end to end
- [ ] Shopping list
- [ ] Events and notifications
