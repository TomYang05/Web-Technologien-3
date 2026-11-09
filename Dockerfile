# Build-Stage: baut das Spring-Boot-Jar mit dem Gradle-Wrapper
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar --no-daemon -x test

# Runtime-Stage: nur das fertige Jar mit einer schlanken JRE
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
# Render setzt PORT selbst, application.properties liest ihn aus
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
