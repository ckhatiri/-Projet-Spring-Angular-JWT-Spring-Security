package com.example.bankapp.controllers;

import com.example.bankapp.dtos.auth.ChangePasswordRequest;
import com.example.bankapp.services.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * @author Chahrazad Khatiri
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Gestion du compte de l'utilisateur authentifié")
public class UserController {

    private final UserService userService;

    @PutMapping("/me/password")
    public void changePassword(@RequestBody @Valid ChangePasswordRequest request, Authentication authentication) {
        userService.changePassword(authentication.getName(), request);
    }
}
