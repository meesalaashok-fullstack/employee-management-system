package com.example.employeemanagement.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.security.SecureRandom;
import java.util.Base64;

public class PasswordTest {
    public static void main(String[] args) {
        byte[] key = new byte[32];

        new SecureRandom().nextBytes(key);

        String secret = Base64.getEncoder()
                .encodeToString(key);

        System.out.println(secret);
    }
}