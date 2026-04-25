package com.bank.ATMProject.dto;

public record LoginRequest(
        String username,
        String password
) {
}
