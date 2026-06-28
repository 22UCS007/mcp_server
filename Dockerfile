# --- build stage: compile the jar with Maven ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B clean package -DskipTests

# --- run stage: small JRE image that runs the jar ---
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/build-monitor-mcp-1.0.0.jar app.jar
EXPOSE 8000
ENTRYPOINT ["java", "-jar", "app.jar"]
