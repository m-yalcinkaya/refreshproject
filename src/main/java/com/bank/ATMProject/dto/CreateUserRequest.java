package com.bank.ATMProject.dto;

import com.bank.ATMProject.model.enums.Role;

import java.util.Set;


public record CreateUserRequest(
        String username,
        String name,
        String surname,
        String email,
        String password,
        Set<Role> authorities
) {
}
