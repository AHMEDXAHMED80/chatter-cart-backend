package dev.ahmed.nanoerp.controller;

import static dev.ahmed.nanoerp.constants.ApiConstants.*;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import dev.ahmed.nanoerp.dto.AuthResponse;
import dev.ahmed.nanoerp.dto.LoginRequest;
import dev.ahmed.nanoerp.dto.RegisterRequest;
import dev.ahmed.nanoerp.service.AuthService;
import dev.ahmed.nanoerp.service.CartService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;


@RestController
@RequestMapping(AUTH_BASE)
public class AuthController {

    private final CartService cartService;
    
    private final AuthService authServices;

    public AuthController(AuthService authServices, CartService cartService){
        this.authServices = authServices;
        this.cartService = cartService;
    }
    

    @PostMapping(AUTH_REGISTER)
    public ResponseEntity <AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse user = authServices.register(request);
        cartService.createDefaultCart(user.getUser().getId());
        return ResponseEntity.ok(user);
    }

    @PostMapping(AUTH_LOGIN)
    public ResponseEntity <AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse user = authServices.login(request);
        return ResponseEntity.ok(user);
    }

    @PostMapping(AUTH_REFRESH)
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody AuthResponse request) {
        String oldRefreshToken = request.getRefreshToken();

        AuthResponse newRefreshToken = authServices.RefreshTokens(oldRefreshToken);

        return ResponseEntity.ok(newRefreshToken);
    }
    
    
}
