package com.tech.fiap.agendamento.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptHashingUtil {

    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public static String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

}
