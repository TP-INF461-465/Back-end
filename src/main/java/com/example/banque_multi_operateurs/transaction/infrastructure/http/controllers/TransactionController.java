package com.example.banque_multi_operateurs.transaction.infrastructure.http.controllers;

import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdCommand;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.auth.application.ports.out.AuthContext;
import com.example.banque_multi_operateurs.auth.domaine.model.AuthUser;
import com.example.banque_multi_operateurs.core.http.responses.SuccessResponse;
import com.example.banque_multi_operateurs.operator.domaine.model.TransactionType;
import com.example.banque_multi_operateurs.transaction.application.useCases.CreateTransactionCommand;
import com.example.banque_multi_operateurs.transaction.application.useCases.CreateTransactionUseCase;
import com.example.banque_multi_operateurs.transaction.application.useCases.GetAccountTransactionsCommand;
import com.example.banque_multi_operateurs.transaction.application.useCases.GetAccountTransactionsUseCase;
import com.example.banque_multi_operateurs.transaction.application.useCases.GetTransactionByIdCommand;
import com.example.banque_multi_operateurs.transaction.application.useCases.GetTransactionByIdUseCase;
import com.example.banque_multi_operateurs.transaction.application.useCases.ProcessTransactionCommand;
import com.example.banque_multi_operateurs.transaction.application.useCases.ProcessTransactionUseCase;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.infrastructure.http.requests.CreateTransactionRequest;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Only for logged-in users: see SecurityConfiguration. */
@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ProcessTransactionUseCase processTransactionUseCase;
    private final GetTransactionByIdUseCase getTransactionByIdUseCase;
    private final GetAccountTransactionsUseCase getAccountTransactionsUseCase;
    private final GetAccountByIdUseCase getAccountByIdUseCase;
    private final AuthContext authContext;

    public TransactionController(CreateTransactionUseCase createTransactionUseCase,
                                 ProcessTransactionUseCase processTransactionUseCase,
                                 GetTransactionByIdUseCase getTransactionByIdUseCase,
                                 GetAccountTransactionsUseCase getAccountTransactionsUseCase,
                                 GetAccountByIdUseCase getAccountByIdUseCase,
                                 AuthContext authContext) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.processTransactionUseCase = processTransactionUseCase;
        this.getTransactionByIdUseCase = getTransactionByIdUseCase;
        this.getAccountTransactionsUseCase = getAccountTransactionsUseCase;
        this.getAccountByIdUseCase = getAccountByIdUseCase;
        this.authContext = authContext;
    }

    /** Creates the transaction and processes it at once: read its status to know if it succeeded. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<Transaction> create(@Valid @RequestBody CreateTransactionRequest request) {
        CreateTransactionCommand command = request.toCommand();
        checkCanCreate(command);

        String id = createTransactionUseCase.execute(command);
        Transaction transaction = processTransactionUseCase.execute(new ProcessTransactionCommand(id));
        return new SuccessResponse<>("Transaction processed", HttpStatus.CREATED.value(), transaction);
    }

    @GetMapping("/{id}")
    public SuccessResponse<Transaction> getById(@PathVariable String id) {
        Transaction transaction = getTransactionByIdUseCase.execute(new GetTransactionByIdCommand(id));

        if (!isAdmin() && !isMine(transaction.getSourceAccountId()) && !isMine(transaction.getDestinationAccountId())) {
            throw new AccessDeniedException("This transaction belongs to another user");
        }
        return new SuccessResponse<>("Transaction found", HttpStatus.OK.value(), transaction);
    }

    /** History of one account. */
    @GetMapping
    public SuccessResponse<List<Transaction>> getByAccount(@RequestParam String accountId) {
        if (!isAdmin() && !isMine(accountId)) {
            throw new AccessDeniedException("This account belongs to another user");
        }
        List<Transaction> transactions =
                getAccountTransactionsUseCase.execute(new GetAccountTransactionsCommand(accountId));
        return new SuccessResponse<>("Transactions found", HttpStatus.OK.value(), transactions);
    }

    /** Only an ADMIN can deposit, and only the owner can take money from an account. */
    private void checkCanCreate(CreateTransactionCommand command) {
        if (command.type() == TransactionType.DEPOSIT) {
            if (!isAdmin()) {
                throw new AccessDeniedException("Only an ADMIN can make a deposit");
            }
        } else if (command.sourceAccountId() != null && !isMine(command.sourceAccountId())) {
            throw new AccessDeniedException("The source account belongs to another user");
        }
    }

    private boolean isAdmin() {
        return currentUser().role() == Role.ADMIN;
    }

    private boolean isMine(String accountId) {
        // No source for a deposit, no destination for a withdrawal
        if (accountId == null) {
            return false;
        }
        Account account = getAccountByIdUseCase.execute(new GetAccountByIdCommand(accountId));
        return account.getUserId().equals(currentUser().id());
    }

    private AuthUser currentUser() {
        return authContext.getUser().orElseThrow();
    }
}
