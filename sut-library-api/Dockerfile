# --- Build stage ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY sut-library-api/pom.xml sut-library-api/pom.xml
COPY performance-tests/pom.xml performance-tests/pom.xml
COPY mobile-tests/pom.xml mobile-tests/pom.xml
RUN mvn -B -pl sut-library-api -am dependency:go-offline
COPY sut-library-api/src sut-library-api/src
RUN mvn -B -pl sut-library-api -am package -DskipTests

# --- Runtime stage ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /workspace/sut-library-api/target/*.jar app.jar
RUN chown -R app:app /app
USER app
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=20s --retries=5 \
    CMD wget -q --spider http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","/app/app.jar"]
