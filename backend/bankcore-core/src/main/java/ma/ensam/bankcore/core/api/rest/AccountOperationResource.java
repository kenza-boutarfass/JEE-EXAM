package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import ma.ensam.bankcore.core.application.AccountServiceBean;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.account.AccountOperationsPageDto;
import ma.ensam.bankcore.core.dto.account.BankAccountResponseDto;
import ma.ensam.bankcore.core.dto.account.CashOperationRequestDto;
import ma.ensam.bankcore.core.dto.account.MonthlyStatementDto;

/**
 * Opérations de compte :
 * - lecture interdite au rôle ADMIN (section 4 du cahier des charges) ;
 * - dépôts et retraits en agence réservés à CAISSIER / DIRECTEUR_AGENCE.
 */
@Path("/accounts/{accountId}/operations")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"CONSEILLER", "CAISSIER", "DIRECTEUR_AGENCE", "COMPTABLE", "CLIENT"})
public class AccountOperationResource {
    @EJB
    private AccountServiceBean accountService;

    @GET
    public AccountOperationsPageDto findOperations(
            @PathParam("accountId") @Positive long accountId,
            @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @QueryParam("size") @DefaultValue("20") @Min(1) @Max(100) int size
    ) {
        return accountService.findOperations(accountId, page, size);
    }

    @GET
    @Path("/statement")
    public MonthlyStatementDto monthlyStatement(
            @PathParam("accountId") @Positive long accountId,
            @QueryParam("year") @Min(2000) @Max(2100) int year,
            @QueryParam("month") @Min(1) @Max(12) int month
    ) {
        return accountService.monthlyStatement(accountId, year, month);
    }

    @POST
    @Path("/deposit")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"CAISSIER", "DIRECTEUR_AGENCE"})
    public BankAccountResponseDto deposit(
            @PathParam("accountId") @Positive long accountId,
            @NotNull @Valid CashOperationRequestDto request
    ) {
        return accountService.deposit(
                accountId,
                new Money(request.amount(), request.currency()),
                request.description()
        );
    }

    @POST
    @Path("/withdraw")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"CAISSIER", "DIRECTEUR_AGENCE"})
    public BankAccountResponseDto withdraw(
            @PathParam("accountId") @Positive long accountId,
            @NotNull @Valid CashOperationRequestDto request
    ) {
        return accountService.withdraw(
                accountId,
                new Money(request.amount(), request.currency()),
                request.description()
        );
    }
}
