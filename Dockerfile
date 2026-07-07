FROM eclipse-temurin:21-jre

WORKDIR /app
COPY build/libs/dpp-database-0.0.1-SNAPSHOT.jar /app/dpp-database.jar

ENTRYPOINT ["java", "-jar", "/app/dpp-database.jar"]
