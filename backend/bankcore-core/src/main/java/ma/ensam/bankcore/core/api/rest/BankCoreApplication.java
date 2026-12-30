package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.DeclareRoles;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api/v1")
@DeclareRoles({
        "ADMIN",
        "CONSEILLER",
        "CAISSIER",
        "ANALYSTE_RISQUE",
        "DIRECTEUR_AGENCE",
        "COMPTABLE",
        "CLIENT",
        "BANKCORE_API_USER"
})
public class BankCoreApplication extends Application {
}
