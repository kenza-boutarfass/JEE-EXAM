FROM quay.io/wildfly/wildfly:33.0.2.Final-jdk21
COPY --chown=1000:0 target/notification-service-0.1.0-SNAPSHOT.jar /opt/jboss/wildfly/standalone/deployments/notification-service.jar
USER 1000
