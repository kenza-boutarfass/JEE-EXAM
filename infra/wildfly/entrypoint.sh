#!/bin/bash
set -euo pipefail

JBOSS_HOME="${JBOSS_HOME:-/opt/jboss/wildfly}"
CONFIG_NAME="standalone-full.xml"
CONFIG="$JBOSS_HOME/standalone/configuration/$CONFIG_NAME"

PG_HOST="${POSTGRES_HOST:-postgres}"
PG_PORT="${POSTGRES_PORT:-5432}"
PG_DB="${POSTGRES_DB:-bankcore_demo}"
PG_USER="${POSTGRES_USER:-bankcore}"
PG_PASSWORD="${POSTGRES_PASSWORD:-change-me-local}"

escape_cli() {
    printf '%s' "$1" | sed 's/\\/\\\\/g; s/"/\\"/g'
}

if ! grep -q 'name="BankCoreDS"' "$CONFIG"; then
    CLI_FILE="/tmp/bankcore-configure.cli"
    cat > "$CLI_FILE" <<EOF
embed-server --server-config=$CONFIG_NAME --std-out=echo
/subsystem=datasources/jdbc-driver=postgresql:add(driver-name=postgresql,driver-module-name=org.postgresql,driver-class-name=org.postgresql.Driver,driver-xa-datasource-class-name=org.postgresql.xa.PGXADataSource)
data-source add --name=BankCoreDS --jndi-name=java:jboss/datasources/BankCoreDS --driver-name=postgresql --connection-url="jdbc:postgresql://${PG_HOST}:${PG_PORT}/${PG_DB}" --user-name="$(escape_cli "$PG_USER")" --password="$(escape_cli "$PG_PASSWORD")" --jta=true --min-pool-size=1 --max-pool-size=10 --background-validation=true --valid-connection-checker-class-name=org.jboss.jca.adapters.jdbc.extensions.postgres.PostgreSQLValidConnectionChecker --exception-sorter-class-name=org.jboss.jca.adapters.jdbc.extensions.postgres.PostgreSQLExceptionSorter
/subsystem=ee/service=default-bindings:write-attribute(name=datasource,value=java:jboss/datasources/BankCoreDS)
/subsystem=messaging-activemq/server=default/jms-queue=TransferQueue:add(entries=["java:/jms/queue/TransferQueue"])
/subsystem=messaging-activemq/server=default/jms-topic=BusinessEventsTopic:add(entries=["java:/jms/topic/BusinessEventsTopic"])
stop-embedded-server
EOF
    "$JBOSS_HOME/bin/jboss-cli.sh" --file="$CLI_FILE"
fi

exec "$JBOSS_HOME/bin/standalone.sh" -c "$CONFIG_NAME" -b 0.0.0.0 -bmanagement 0.0.0.0
