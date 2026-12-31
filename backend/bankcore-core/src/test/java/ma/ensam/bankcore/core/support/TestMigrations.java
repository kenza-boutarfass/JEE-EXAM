package ma.ensam.bankcore.core.support;

import org.h2.tools.RunScript;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Objects;

public final class TestMigrations {
    private static final String[] SCRIPTS = {
            "/db/migration/V1__client_account_model.sql",
            "/db/migration/V2__client_documents.sql",
            "/db/migration/V3__beneficiaries.sql",
            "/db/migration/V4__transfers.sql",
            "/db/migration/V5__scheduled_transfers_and_rm01.sql",
            "/db/migration/V6__credits_and_rm02.sql",
            "/db/migration/V7__admin_delegations_and_audit_rm08.sql",
            "/db/migration/V8__agency_products_many_to_many.sql"
    };

    private TestMigrations() {
    }

    public static void apply(String jdbcUrl) throws Exception {
        try (Connection connection = DriverManager.getConnection(jdbcUrl, "sa", "")) {
            for (String script : SCRIPTS) {
                try (InputStreamReader reader = new InputStreamReader(
                        Objects.requireNonNull(TestMigrations.class.getResourceAsStream(script)),
                        StandardCharsets.UTF_8
                )) {
                    RunScript.execute(connection, reader);
                }
            }
        }
    }
}
