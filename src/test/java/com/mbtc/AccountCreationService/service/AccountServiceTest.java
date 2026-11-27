package com.mbtc.AccountCreationService.service;


import com.mbtc.AccountCreationService.Dto.AccountResponseDTO;
import com.mbtc.AccountCreationService.Dto.SavingsResponseDTO;
import com.mbtc.AccountCreationService.Model.entity.Account;
import com.mbtc.AccountCreationService.Model.entity.AccountType;
import com.mbtc.AccountCreationService.Model.entity.Savings;
import com.mbtc.AccountCreationService.Repository.AccountRepo;
import com.mbtc.AccountCreationService.Service.impl.AccountServiceImpl;
import com.mbtc.AccountCreationService.Util.NumberGenerator;
import com.mbtc.AccountCreationService.Util.PayloadUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepo accountRepo;

    @Mock
    private NumberGenerator numberGenerator;

    @Mock
    private PayloadUtil payloadUtil;

    @InjectMocks
    private AccountServiceImpl accountService;

    @Test
    void createAccount_shouldReturnDuplicateEmail_WhenEmailAlreadyExists() {

        Account account = new Account();
        account.setCustomerEmail("test@gmail.com");

        when(accountRepo.existsByCustomerEmail("test@gmail.com"))
                .thenReturn(true);

        AccountResponseDTO expectedResponse = new AccountResponseDTO();

        when(payloadUtil.statusResponse(null, 002))
                .thenReturn(expectedResponse);

        AccountResponseDTO response = accountService.createAccount(account);

        assertNotNull(response);

        verify(accountRepo).existsByCustomerEmail("test@gmail.com");
        verify(accountRepo, never()).save(any(Account.class));
        verify(numberGenerator, never()).generate();
    }

    @Test
    void createAccount_shouldCreateAccount_WhenEmailDoesNotExist() {

        Account account = new Account();
        account.setCustomerEmail("test@gmail.com");

        when(accountRepo.existsByCustomerEmail("test@gmail.com"))
                .thenReturn(false);

        when(numberGenerator.generate())
                .thenReturn("1234567890");

        when(accountRepo.existsByCustomerNumber("1234567890"))
                .thenReturn(false);

        when(accountRepo.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponseDTO expectedResponse = new AccountResponseDTO();

        when(payloadUtil.statusResponse("1234567890", 001))
                .thenReturn(expectedResponse);

        AccountResponseDTO response = accountService.createAccount(account);

        assertNotNull(response);
        assertEquals("1234567890", account.getCustomerNumber());

        verify(accountRepo).save(account);
        verify(payloadUtil).statusResponse("1234567890", 001);
    }

    @Test
    void createAccount_shouldGenerateAnotherCustomerNumber_WhenNumberAlreadyExists() {

        Account account = new Account();
        account.setCustomerEmail("test@gmail.com");

        when(accountRepo.existsByCustomerEmail("test@gmail.com"))
                .thenReturn(false);

        when(numberGenerator.generate())
                .thenReturn("1111111111")
                .thenReturn("2222222222");

        when(accountRepo.existsByCustomerNumber("1111111111"))
                .thenReturn(true);

        when(accountRepo.existsByCustomerNumber("2222222222"))
                .thenReturn(false);

        when(accountRepo.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponseDTO expectedResponse = new AccountResponseDTO();

        when(payloadUtil.statusResponse("2222222222", 001))
                .thenReturn(expectedResponse);

        AccountResponseDTO response = accountService.createAccount(account);

        assertNotNull(response);
        assertEquals("2222222222", account.getCustomerNumber());

        verify(numberGenerator, times(2)).generate();
        verify(accountRepo).save(account);
    }



    @Test
    void findAccount_shouldReturnNotFound_WhenCustomerNumberDoesNotExist() {

        String customerNumber = "1234567890";

        when(accountRepo.findByCustomerNumber(customerNumber))
                .thenReturn(Optional.empty());

        AccountResponseDTO statusResponse = new AccountResponseDTO();
        statusResponse.setTransactionStatusCode(004);
        statusResponse.setTransactionStatusDescription("Customer Account not found");

        when(payloadUtil.statusResponse(null, 004))
                .thenReturn(statusResponse);

        AccountResponseDTO response = accountService.findAccount(customerNumber);

        assertNotNull(response);
        assertEquals(4, response.getTransactionStatusCode());
        assertEquals("Customer Account not found",
                response.getTransactionStatusDescription());

        verify(accountRepo).findByCustomerNumber(customerNumber);
    }

    @Test
    void findAccount_shouldReturnNotFoundStatus_WhenCustomerNumberDoesNotExist() {

        AccountResponseDTO statusResponse = new AccountResponseDTO();
        statusResponse.setTransactionStatusCode(404);
        statusResponse.setTransactionStatusDescription("Customer Account not found");

        when(accountRepo.findByCustomerNumber("1234567890"))
                .thenReturn(Optional.empty());

        when(payloadUtil.statusResponse(null, 004))
                .thenReturn(statusResponse);

        AccountResponseDTO response =
                accountService.findAccount("1234567890");

        assertNotNull(response);

        assertNull(response.getCustomerNumber());

        assertEquals(404, response.getTransactionStatusCode());
        assertEquals("Customer Account not found",
                response.getTransactionStatusDescription());

        verify(accountRepo).findByCustomerNumber("1234567890");
        verify(payloadUtil).statusResponse(null, 004);
    }

    @Test
    void findAccount_shouldReturnSavingsDetails_WhenCustomerHasSavingsAccounts() {

        Savings savings = new Savings();
        savings.setAccountNumber("9876543210");
        savings.setAccountType(AccountType.S);
        savings.setAvailableBalance(new BigDecimal("5000.00"));

        Account account = new Account();
        account.setCustomerNumber("1234567890");
        account.setCustomerName("John Doe");
        account.setSavings(Arrays.asList(savings));

        AccountResponseDTO statusResponse = new AccountResponseDTO();
        statusResponse.setTransactionStatusCode(302);
        statusResponse.setTransactionStatusDescription("Customer Account found");

        when(accountRepo.findByCustomerNumber("1234567890"))
                .thenReturn(Optional.of(account));

        when(payloadUtil.statusResponse(null, 003))
                .thenReturn(statusResponse);

        AccountResponseDTO response =
                accountService.findAccount("1234567890");

        assertNotNull(response);
        assertEquals("1234567890", response.getCustomerNumber());
        assertEquals("John Doe", response.getCustomerName());

        assertNotNull(response.getSavings());
        assertEquals(1, response.getSavings().size());

        SavingsResponseDTO savingsResponse = response.getSavings().get(0);

        assertEquals("9876543210", savingsResponse.getAccountNumber());
        assertEquals(AccountType.S, savingsResponse.getAccountType());
        assertEquals(new BigDecimal("5000.00"),
                savingsResponse.getAvailableBalance());

        assertEquals(302, response.getTransactionStatusCode());
        assertEquals("Customer Account found",
                response.getTransactionStatusDescription());

        verify(accountRepo).findByCustomerNumber("1234567890");
        verify(payloadUtil).statusResponse(null, 003);
    }
}
