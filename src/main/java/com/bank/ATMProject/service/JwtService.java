package com.bank.ATMProject.service;

import com.bank.ATMProject.model.RefreshToken;
import com.bank.ATMProject.repository.RefreshTokenRepository;
import com.bank.ATMProject.security.TokenPair;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.key}")
    private String SECRET;


    public String generateToken(String username) {
        String token = Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 2))
                .signWith(getSignKey())
                .compact();
        log.debug("Access token generated for user {}", username);
        return token;
    }

    public RefreshToken generateRefreshToken(String username) {
        refreshTokenRepository.markAllAsUsedByUsername(username);

        String refreshTokenValue = UUID.randomUUID() + "-" + System.currentTimeMillis();
        LocalDateTime expiryDate = LocalDateTime.now().plusDays(7);

        return refreshTokenRepository.save(new RefreshToken(refreshTokenValue, username, expiryDate));
    }

    public TokenPair generateTokenPair(UserDetails userDetails){
        String accessToken = generateToken(userDetails.getUsername());
        RefreshToken refreshToken = generateRefreshToken(userDetails.getUsername());
        return new TokenPair(accessToken, refreshToken.getToken());
    }

    public String refreshAccessToken(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("Refresh token is expired");
        }

        if(refreshToken.isUsed()){
            throw new RuntimeException("Refresh token is used");
        }

        refreshToken.setUsed(true);
        refreshTokenRepository.save(refreshToken);

        return refreshToken.getUsername();
    }


    public boolean validateRefreshToken(String refreshTokenValue){
        return refreshTokenRepository.findByToken(refreshTokenValue)
                .map(token -> !token.isExpired() && !token.isUsed())
                .orElse(false);
    }

    public void revokeAllRefreshTokens(String username){
        refreshTokenRepository.deleteByUsername(username);
    }

    public void cleanupExpiredTokens(){
        refreshTokenRepository.deleteExpiredTokens(LocalDateTime.now());
    }


    public Boolean validateToken(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        Date expirationDate = extractExpiration(token);
        boolean isValid = (userDetails.getUsername().equals(username)) && expirationDate.after(new Date(System.currentTimeMillis()));
        log.debug("Token validation for user {}: {}", username, isValid);
        return isValid;
    }

    public Boolean validateRefreshToken(String token, UserDetails userDetails){
        String username = extractUsername(token);
        Date expirationDate = extractExpiration(token);
        boolean isValid = (userDetails.getUsername().equals(username)) && expirationDate.after(new Date(System.currentTimeMillis()));
        log.debug("Refresh token validation for user {}: {}", username, isValid);
        return isValid;
    }


    public String extractUsername(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    public Date extractExpiration(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration();
    }


    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }


    private SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
