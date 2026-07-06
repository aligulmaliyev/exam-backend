FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY gradlew gradle.properties settings.gradle build.gradle ./
COPY gradle ./gradle
RUN ./gradlew dependencies --no-daemon || true
COPY src ./src
RUN ./gradlew clean build -x test --no-daemon --no-build-cache

FROM eclipse-temurin:21-jre-alpine
ENV TZ=UTC
RUN addgroup -S examapp && adduser -S examapp -G examapp
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
RUN chown examapp:examapp app.jar
USER examapp
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-XX:InitialRAMPercentage=50.0", "-jar", "app.jar"]
