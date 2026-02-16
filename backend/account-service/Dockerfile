FROM maven:3.9.8-eclipse-temurin-17 AS builder
WORKDIR /workspace
COPY . .
RUN mvn -pl account-service -am clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /workspace/account-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
