# Stage 1: build the jar with Maven and the full JDK
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app
# Dependencies get their own layer, so changing code doesn't download them again
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src src
RUN mvn -B -q package -DskipTests

# Stage 2: only the jar and a small Java runtime end up in the final image
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
RUN adduser -D -H keywarden
COPY --from=build /app/target/keywarden-backend-*.jar app.jar
USER keywarden
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
