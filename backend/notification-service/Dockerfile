# syntax=docker/dockerfile:1
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /build
COPY pom.xml ./
COPY frontend/portal-web/pom.xml frontend/portal-web/pom.xml
COPY backend/bankcore-core/pom.xml backend/bankcore-core/pom.xml
COPY backend/notification-service/pom.xml backend/notification-service/pom.xml
COPY backend/card-service/pom.xml backend/card-service/pom.xml
COPY backend/fraud-service/pom.xml backend/fraud-service/pom.xml
COPY backend/central-bank-soap/pom.xml backend/central-bank-soap/pom.xml
COPY backend/compliance-service/pom.xml backend/compliance-service/pom.xml
COPY backend/api-gateway/pom.xml backend/api-gateway/pom.xml
COPY backend/bankcore-core/src backend/bankcore-core/src
COPY backend/notification-service/src backend/notification-service/src
RUN --mount=type=cache,id=bankcore-m2,target=/root/.m2 \
    MAVEN_OPTS="-Djava.net.preferIPv4Stack=true" \
    mvn --batch-mode -Dmaven.wagon.httpconnectionManager.ttlSeconds=25 -Dmaven.wagon.http.retryHandler.count=3 -pl backend/notification-service -am package -DskipTests

FROM quay.io/wildfly/wildfly:33.0.2.Final-jdk21
COPY --from=builder --chown=1000:0 /build/backend/notification-service/target/notification-service-0.1.0-SNAPSHOT.jar /opt/jboss/wildfly/standalone/deployments/notification-service.jar
USER 1000
EXPOSE 8080 9990
