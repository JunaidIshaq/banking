FROM maven:3.9.8-eclipse-temurin-17 AS builder
WORKDIR /workspace
COPY . .
RUN mvn -pl discovery-service -am clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /workspace/discovery-service/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
