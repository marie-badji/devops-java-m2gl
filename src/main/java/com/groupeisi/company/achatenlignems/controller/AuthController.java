package com.groupeisi.company.achatenlignems.controller;


import com.groupeisi.company.achatenlignems.dto.JwtResponse;
import com.groupeisi.company.achatenlignems.dto.LoginRequest;
import com.groupeisi.company.achatenlignems.dto.UserAccountDTO;
import com.groupeisi.company.achatenlignems.entities.UserAccount;
import com.groupeisi.company.achatenlignems.repository.UserAccountRepository;
import com.groupeisi.company.achatenlignems.security.JwtUtils;
import com.groupeisi.company.achatenlignems.service.UserAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Login et Register")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserAccountService userAccountService;
    private final UserAccountRepository userAccountRepository;
    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    @Operation(summary = "Connexion - retourne un token JWT")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtils.generateToken(userDetails.getUsername());

        UserAccount user = userAccountRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();

        JwtResponse response = new JwtResponse();
        response.setToken(token);
        response.setType("Bearer");
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    @Operation(summary = "Inscription - crée un nouveau compte")
    public ResponseEntity<UserAccountDTO> register(@Valid @RequestBody UserAccountDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userAccountService.create(dto));
    }
}
