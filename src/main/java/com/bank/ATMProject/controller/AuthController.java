package com.bank.ATMProject.controller;

import com.bank.ATMProject.dto.LogoutRequest;
import com.bank.ATMProject.dto.*;
import com.bank.ATMProject.security.TokenPair;
import com.bank.ATMProject.service.JwtService;
import com.bank.ATMProject.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest){
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.username(),
                            loginRequest.password())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            TokenPair tokenPair = jwtService.generateTokenPair(userDetails);


            return ResponseEntity.ok(Map.of(
                    "sonuç:", "Login başarılı",
                    "accessToken", tokenPair.getAccessToken(),
                    "refreshToken", tokenPair.getRefreshToken(),
                    "username", userDetails.getUsername()
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Geçersiz kullanıcı adı veya şifre");
        }
    }


    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            String username = jwtService.refreshAccessToken(request.refreshToken());
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            TokenPair newTokenPair = jwtService.generateTokenPair(userDetails);

            return ResponseEntity.ok(Map.of(
                    "sonuç:", "Token yenileme başarılı",
                    "accessToken", newTokenPair.getAccessToken(),
                    "refreshToken", newTokenPair.getRefreshToken()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Geçersiz veya süresi dolmuş refresh token");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody LogoutRequest request) {
        try {
            String username = jwtService.extractUsername(request.accessToken());
            jwtService.revokeAllRefreshTokens(username);

            return ResponseEntity.ok("Logout başarılı");
        } catch (Exception e) {

            return ResponseEntity.badRequest().body("Logout işlemi başarısız");
        }
    }


    @PostMapping("/register")
    public ResponseEntity<String> addNewUser(@RequestBody CreateUserRequest request) {
        userService.createUser(request);
        return ResponseEntity.ok("User created successfully");
    }
}
