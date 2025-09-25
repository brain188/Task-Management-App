# ---- Build stage ----
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml and resolve dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build the JAR
COPY src ./src
RUN mvn clean package -DskipTests -Pclassic

# ---- Run stage ----
FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app

# Copy the built JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Expose the port defined in application.yml
EXPOSE 8082

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
