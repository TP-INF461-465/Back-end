package com.example.banque_multi_operateurs.operator.infrastructure.http.controllers;

import com.example.banque_multi_operateurs.auth.application.ports.out.AuthContext;
import com.example.banque_multi_operateurs.core.application.ports.in.PageResult;
import com.example.banque_multi_operateurs.core.http.responses.SuccessResponse;
import com.example.banque_multi_operateurs.operator.application.useCases.CreateOperatorUseCase;
import com.example.banque_multi_operateurs.operator.application.useCases.DeleteOperatorCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.DeleteOperatorUseCase;
import com.example.banque_multi_operateurs.operator.application.useCases.GetAllOperatorsCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.GetAllOperatorsUseCase;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdCommand;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.application.useCases.UpdateOperatorUseCase;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.infrastructure.http.requests.CreateOperatorRequest;
import com.example.banque_multi_operateurs.operator.infrastructure.http.requests.UpdateOperatorRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Logged-in users can read, only ADMIN can write: see SecurityConfiguration. */
@RestController
@RequestMapping("/operators")
public class OperatorController {

    private final CreateOperatorUseCase createOperatorUseCase;
    private final UpdateOperatorUseCase updateOperatorUseCase;
    private final GetOperatorByIdUseCase getOperatorByIdUseCase;
    private final GetAllOperatorsUseCase getAllOperatorsUseCase;
    private final DeleteOperatorUseCase deleteOperatorUseCase;
    private final AuthContext authContext;

    public OperatorController(CreateOperatorUseCase createOperatorUseCase,
                              UpdateOperatorUseCase updateOperatorUseCase,
                              GetOperatorByIdUseCase getOperatorByIdUseCase,
                              GetAllOperatorsUseCase getAllOperatorsUseCase,
                              DeleteOperatorUseCase deleteOperatorUseCase,
                              AuthContext authContext) {
        this.createOperatorUseCase = createOperatorUseCase;
        this.updateOperatorUseCase = updateOperatorUseCase;
        this.getOperatorByIdUseCase = getOperatorByIdUseCase;
        this.getAllOperatorsUseCase = getAllOperatorsUseCase;
        this.deleteOperatorUseCase = deleteOperatorUseCase;
        this.authContext = authContext;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<String> create(@Valid @RequestBody CreateOperatorRequest request) {
        String createdBy = authContext.getUser().orElseThrow().id();
        String id = createOperatorUseCase.execute(request.toCommand(createdBy));
        return new SuccessResponse<>("Operator created", HttpStatus.CREATED.value(), id);
    }

    @GetMapping
    public SuccessResponse<PageResult<Operator>> getAll(@RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        PageResult<Operator> operators = getAllOperatorsUseCase.execute(new GetAllOperatorsCommand(page, size));
        return new SuccessResponse<>("Operators found", HttpStatus.OK.value(), operators);
    }

    @GetMapping("/{id}")
    public SuccessResponse<Operator> getById(@PathVariable String id) {
        Operator operator = getOperatorByIdUseCase.execute(new GetOperatorByIdCommand(id));
        return new SuccessResponse<>("Operator found", HttpStatus.OK.value(), operator);
    }

    @PutMapping("/{id}")
    public SuccessResponse<String> update(@PathVariable String id, @Valid @RequestBody UpdateOperatorRequest request) {
        updateOperatorUseCase.execute(request.toCommand(id));
        return new SuccessResponse<>("Operator updated", HttpStatus.OK.value(), id);
    }

    @DeleteMapping("/{id}")
    public SuccessResponse<String> delete(@PathVariable String id) {
        deleteOperatorUseCase.execute(new DeleteOperatorCommand(id));
        return new SuccessResponse<>("Operator deleted", HttpStatus.OK.value(), id);
    }
}
