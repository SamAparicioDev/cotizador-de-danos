FROM gradle:8.9-jdk21-alpine AS build
WORKDIR /app
COPY build.gradle.kts settings.gradle.kts ./
RUN gradle dependencies --no-daemon -q || true
COPY src src
RUN gradle bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S ohs && adduser -S ohs -G ohs
COPY --from=build /app/build/libs/*.jar app.jar
USER ohs
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
