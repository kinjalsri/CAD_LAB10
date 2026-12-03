FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:17-jre-jammy
RUN groupadd --system --gid 10001 appuser && useradd --system --uid 10001 --gid appuser --no-create-home appuser
WORKDIR /app
COPY --from=build --chown=appuser:appuser /workspace/target/cadlab10-1.0.0.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]