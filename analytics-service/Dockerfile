FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY common common
COPY api-gateway api-gateway
COPY auth-service auth-service
COPY patient-service patient-service
COPY appointment-service appointment-service
COPY billing-service billing-service
COPY pharmacy-service pharmacy-service
COPY notification-service notification-service
COPY analytics-service analytics-service
RUN mvn -pl analytics-service -am package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/analytics-service/target/*.jar app.jar
EXPOSE 8087
ENTRYPOINT ["java", "-jar", "app.jar"]
