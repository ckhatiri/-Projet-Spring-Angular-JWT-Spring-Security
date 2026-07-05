package com.example.bankapp.controllers;

import com.example.bankapp.dtos.auth.AuthResponse;
import com.example.bankapp.dtos.auth.LoginRequest;
import com.example.bankapp.dtos.auth.RegisterRequest;
import com.example.bankapp.entities.AppRole;
import com.example.bankapp.entities.AppUser;
import com.example.bankapp.exceptions.UsernameAlreadyExistsException;
import com.example.bankapp.repositories.AppRoleRepository;
import com.example.bankapp.repositories.AppUserRepository;
import com.example.bankapp.security.JwtService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Chahrazad Khatiri
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Inscription et connexion (JWT)")
public class AuthController {

    private final AppUserRepository userRepository;
    private final AppRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public AuthResponse register(@RequestBody @Valid RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameAlreadyExistsException("Ce nom d'utilisateur est déjà pris");
        }

        // Récupérer ou créer le rôle par défaut "USER"
        AppRole userRole = roleRepository.findByRoleName("USER");
        if (userRole == null) {
            userRole = new AppRole();
            userRole.setRoleName("USER");
            userRole = roleRepository.save(userRole);
        }

        AppUser user = new AppUser();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRoles(List.of(userRole));

        userRepository.save(user);

        String jwtToken = jwtService.generateToken(user);
        return new AuthResponse(jwtToken);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest request) {
        // Authentifie l'utilisateur via Spring Security (lève BadCredentialsException si invalide)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow();

        String jwtToken = jwtService.generateToken(user);
        return new AuthResponse(jwtToken);
    }
}
