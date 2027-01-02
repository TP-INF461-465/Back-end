package com.example.banque_multi_operateurs.account.infrastructure.http.controllers;

import com.example.banque_multi_operateurs.account.application.useCases.CreateAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DeleteAccountCommand;
import com.example.banque_multi_operateurs.account.application.useCases.DeleteAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdCommand;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetUserAccountsCommand;
import com.example.banque_multi_operateurs.account.application.useCases.GetUserAccountsUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.account.infrastructure.http.requests.CreateAccountRequest;
import com.example.banque_multi_operateurs.auth.application.ports.out.AuthContext;
import com.example.banque_multi_operateurs.auth.domaine.model.AuthUser;
import com.example.banque_multi_operateurs.core.http.responses.SuccessResponse;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Only for logged-in users: see SecurityConfiguration. */
@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final CreateAccountUseCase createAccountUseCase;
    private final GetAccountByIdUseCase getAccountByIdUseCase;
    private final GetUserAccountsUseCase getUserAccountsUseCase;
    private final DeleteAccountUseCase deleteAccountUseCase;
    private final AuthContext authContext;

    public AccountController(CreateAccountUseCase createAccountUseCase,
                             GetAccountByIdUseCase getAccountByIdUseCase,
                             GetUserAccountsUseCase getUserAccountsUseCase,
                             DeleteAccountUseCase deleteAccountUseCase,
                             AuthContext authContext) {
        this.createAccountUseCase = createAccountUseCase;
        this.getAccountByIdUseCase = getAccountByIdUseCase;
        this.getUserAccountsUseCase = getUserAccountsUseCase;
        this.deleteAccountUseCase = deleteAccountUseCase;
        this.authContext = authContext;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<String> create(@Valid @RequestBody CreateAccountRequest request) {
        String userId = authContext.getUser().orElseThrow().id();
        String id = createAccountUseCase.execute(request.toCommand(userId));
        return new SuccessResponse<>("Account created", HttpStatus.CREATED.value(), id);
    }

    /** Returns the accounts of the logged-in user. */
    @GetMapping
    public SuccessResponse<List<Account>> getMine() {
        String userId = authContext.getUser().orElseThrow().id();
        List<Account> accounts = getUserAccountsUseCase.execute(new GetUserAccountsCommand(userId));
        return new SuccessResponse<>("Accounts found", HttpStatus.OK.value(), accounts);
    }

    @GetMapping("/{id}")
    public SuccessResponse<Account> getById(@PathVariable String id) {
        Account account = findAllowedAccount(id);
        return new SuccessResponse<>("Account found", HttpStatus.OK.value(), account);
    }

    @DeleteMapping("/{id}")
    public SuccessResponse<String> delete(@PathVariable String id) {
        findAllowedAccount(id);
        deleteAccountUseCase.execute(new DeleteAccountCommand(id));
        return new SuccessResponse<>("Account deleted", HttpStatus.OK.value(), id);
    }

    /** Only the owner of the account or an ADMIN can access it. */
    private Account findAllowedAccount(String id) {
        AuthUser user = authContext.getUser().orElseThrow();
        Account account = getAccountByIdUseCase.execute(new GetAccountByIdCommand(id));

        if (user.role() != Role.ADMIN && !account.getUserId().equals(user.id())) {
            throw new AccessDeniedException("This account belongs to another user");
        }
        return account;
    }
}
