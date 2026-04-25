package com.bank.ATMProject.security;

import com.bank.ATMProject.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupTask {

    private final JwtService jwtService;

    @Scheduled(cron = "0 0 2 * * ?") // Run every hour
    public void cleanupExpiredTokens(){
        jwtService.cleanupExpiredTokens();
        log.info("Expired tokens cleaned up");
    }



}
