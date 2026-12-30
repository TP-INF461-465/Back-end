package com.example.banque_multi_operateurs.user.infrastructure.http.controllers;

import com.example.banque_multi_operateurs.core.http.responses.SuccessResponse;
import com.example.banque_multi_operateurs.user.application.useCases.CreateUserUseCase;
import com.example.banque_multi_operateurs.user.application.useCases.UpdateUserUseCase;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.infrastructure.http.requests.CreateUserRequest;
import com.example.banque_multi_operateurs.user.infrastructure.http.requests.UpdateUserRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;

    public UserController(CreateUserUseCase createUserUseCase, UpdateUserUseCase updateUserUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<String> create(@Valid @RequestBody CreateUserRequest request) {
        String id = createUserUseCase.execute(request.toCommand(Role.CLIENT));
        return new SuccessResponse<>("User created", HttpStatus.CREATED.value(), id);
    }

    @PutMapping("/{id}")
    public SuccessResponse<String> update(@PathVariable String id, @Valid @RequestBody UpdateUserRequest request) {
        updateUserUseCase.execute(request.toCommand(id));
        return new SuccessResponse<>("User updated", HttpStatus.OK.value(), id);
    }
}
