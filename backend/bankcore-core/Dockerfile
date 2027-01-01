# syntax=docker/dockerfile:1
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /build
# The root POM declares all reactor modules; copy every module POM so Maven can
# read the reactor even though only bankcore-core is built here.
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
RUN --mount=type=cache,id=bankcore-m2,target=/root/.m2 \
    MAVEN_OPTS="-Djava.net.preferIPv4Stack=true" \
    mvn --batch-mode -Dmaven.wagon.httpconnectionManager.ttlSeconds=25 -Dmaven.wagon.http.retryHandler.count=3 -pl backend/bankcore-core -am package -DskipTests

FROM quay.io/wildfly/wildfly:33.0.2.Final-jdk21
# Official WildFly image defaults to non-root uid 1000 (jboss), but /opt/jboss
# is not writable by that user. Elevate only for filesystem setup, then drop back.
COPY --from=builder --chown=1000:0 /build/backend/bankcore-core/target/bankcore-core-0.1.0-SNAPSHOT.war /opt/jboss/wildfly/standalone/deployments/bankcore-core.war
COPY --from=builder --chown=1000:0 /build/backend/bankcore-core/target/lib/postgresql-42.7.15.jar /opt/jboss/wildfly/modules/org/postgresql/main/postgresql-42.7.15.jar
COPY --chown=1000:0 infra/wildfly/module.xml /opt/jboss/wildfly/modules/org/postgresql/main/module.xml
COPY --chown=1000:0 infra/wildfly/entrypoint.sh /opt/jboss/bankcore/entrypoint.sh
USER root
RUN chmod +x /opt/jboss/bankcore/entrypoint.sh \
    && mkdir -p /opt/jboss/bankcore-documents \
    && chown -R 1000:0 /opt/jboss/bankcore-documents /opt/jboss/bankcore/entrypoint.sh
USER 1000

ENV BANKCORE_DOCUMENT_STORAGE=/opt/jboss/bankcore-documents \
    POSTGRES_HOST=postgres \
    POSTGRES_PORT=5432 \
    POSTGRES_DB=bankcore_demo \
    POSTGRES_USER=bankcore \
    POSTGRES_PASSWORD=change-me-local

EXPOSE 8080 9990
ENTRYPOINT ["/opt/jboss/bankcore/entrypoint.sh"]
