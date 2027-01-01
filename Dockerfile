#Build jar
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN sh gradlew :web:bootJar --no-daemon

#Run the jar
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/web/build/libs/web.jar app.jar
USER 1000
ENTRYPOINT ["java", "-jar", "app.jar"]