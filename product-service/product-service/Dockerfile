# Use Java 17 as base image
FROM eclipse-temurin:17-jdk-alpine

# Set working directory inside container
WORKDIR /app

# Copy the built JAR file into container
# Maven builds to target/servicename-0.0.1-SNAPSHOT.jar
COPY target/*.jar app.jar

# Expose the port this service runs on
EXPOSE 8080

# Run the JAR file when container starts
ENTRYPOINT ["java", "-jar", "app.jar"]