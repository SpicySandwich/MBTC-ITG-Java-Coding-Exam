package com.mbtc.AccountCreationService.model;

import com.mbtc.AccountCreationService.Model.entity.Account;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccountTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    // Valid account
    @Test
    void shouldPassValidation_WhenAccountIsValid() {

        Account account = new Account();

        account.setCustomerNumber("12345678");
        account.setCustomerName("Test");
        account.setCustomerMobile("09081234567");
        account.setCustomerEmail("test@gmail.com");
        account.setAddress1("Manila");
        account.setAddress2("Makati");

        assertTrue(validator.validate(account).isEmpty());
    }

    // Customer name is required
    @Test
    void shouldFailValidation_WhenCustomerNameIsEmpty() {

        Account account = createValidAccount();
        account.setCustomerName("");

        assertTrue(
                validator.validate(account).stream()
                        .anyMatch(v -> v.getPropertyPath()
                                .toString().equals("customerName"))
        );
    }

    // Customer mobile is required
    @Test
    void shouldFailValidation_WhenCustomerMobileIsEmpty() {

        Account account = createValidAccount();
        account.setCustomerMobile("");

        assertTrue(
                validator.validate(account).stream()
                        .anyMatch(v -> v.getPropertyPath()
                                .toString().equals("customerMobile"))
        );
    }

    // Invalid email
    @Test
    void shouldFailValidation_WhenEmailIsInvalid() {

        Account account = createValidAccount();
        account.setCustomerEmail("invalid-email");

        assertTrue(
                validator.validate(account).stream()
                        .anyMatch(v -> v.getPropertyPath()
                                .toString().equals("customerEmail"))
        );
    }

    // Address 1 is required
    @Test
    void shouldFailValidation_WhenAddress1IsEmpty() {

        Account account = createValidAccount();
        account.setAddress1("");

        assertTrue(
                validator.validate(account).stream()
                        .anyMatch(v -> v.getPropertyPath()
                                .toString().equals("address1"))
        );
    }

    // Customer name exceeds 50 characters
    @Test
    void shouldFailValidation_WhenCustomerNameExceeds50Characters() {

        Account account = createValidAccount();

        StringBuilder name = new StringBuilder();
        for (int i = 0; i < 51; i++) {
            name.append("A");
        }

        account.setCustomerName(name.toString());

        assertTrue(
                validator.validate(account).stream()
                        .anyMatch(v -> v.getPropertyPath()
                                .toString().equals("customerName"))
        );
    }

    // Address 2 is optional
    @Test
    void shouldPassValidation_WhenAddress2IsNull() {

        Account account = createValidAccount();
        account.setAddress2(null);

        assertTrue(validator.validate(account).isEmpty());
    }

    private Account createValidAccount() {

        Account account = new Account();

        account.setCustomerNumber("12345678");
        account.setCustomerName("Test");
        account.setCustomerMobile("09081234567");
        account.setCustomerEmail("test@gmail.com");
        account.setAddress1("Manila");
        account.setAddress2("Makati");

        return account;
    }


}
