package com.mbtc.AccountCreationService.Util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class NumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    public String generate() {
        long number = 10000000000L +
                (Math.abs(RANDOM.nextLong()) % 90000000000L);

        return String.valueOf(number);
    }
}
