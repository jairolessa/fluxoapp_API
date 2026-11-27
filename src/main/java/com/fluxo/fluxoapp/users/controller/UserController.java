package com.fluxo.fluxoapp.users.controller;

import com.fluxo.fluxoapp.shared.security.CurrentUser;
import com.fluxo.fluxoapp.users.dto.DeleteAccountRequest;
import com.fluxo.fluxoapp.users.dto.PreferredNameRequest;
import com.fluxo.fluxoapp.users.dto.UserResponse;
import com.fluxo.fluxoapp.users.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public UserResponse me() {
        return UserResponse.from(service.get(CurrentUser.id()));
    }

    @PatchMapping("/preferred-name")
    public UserResponse changePreferredName(@Valid @RequestBody PreferredNameRequest req) {
        return UserResponse.from(service.changePreferredName(CurrentUser.id(), req.preferredName()));
    }

    @PostMapping("/deletion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@Valid @RequestBody DeleteAccountRequest req) {
        service.deleteAccount(CurrentUser.id(), req.password());
    }
}
