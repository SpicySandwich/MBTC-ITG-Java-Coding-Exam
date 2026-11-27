package com.mbtc.AccountCreationService.model;

import com.mbtc.AccountCreationService.Model.entity.Account;
import com.mbtc.AccountCreationService.Model.entity.AccountType;
import com.mbtc.AccountCreationService.Model.entity.Savings;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SavingTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldFailValidation_WhenAccountTypeIsNull() {

        Savings savings = Savings.builder()
                .accountNumber("1234567890")
                .accountType(null)
                .build();

        Set<ConstraintViolation<Savings>> violations =
                validator.validate(savings);

        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("accountType")
                        && v.getMessage().equals("Account type is required")));
    }

    @Test
    void shouldPassValidation_WhenAccountTypeIsValid() {

        Savings savings = Savings.builder()
                .accountNumber("1234567890")
                .accountType(AccountType.S)
                .build();

        Set<ConstraintViolation<Savings>> violations =
                validator.validate(savings);

        assertTrue(violations.isEmpty());
    }
}
