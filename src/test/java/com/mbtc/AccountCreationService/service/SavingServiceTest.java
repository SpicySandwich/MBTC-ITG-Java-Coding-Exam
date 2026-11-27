package com.mbtc.AccountCreationService.service;

import com.mbtc.AccountCreationService.Dto.AccountResponseDTO;
import com.mbtc.AccountCreationService.Model.entity.Account;
import com.mbtc.AccountCreationService.Model.entity.AccountType;
import com.mbtc.AccountCreationService.Model.entity.Savings;
import com.mbtc.AccountCreationService.Repository.AccountRepo;
import com.mbtc.AccountCreationService.Repository.SavingRepo;
import com.mbtc.AccountCreationService.Service.impl.SavingServiceImpl;
import com.mbtc.AccountCreationService.Util.NumberGenerator;
import com.mbtc.AccountCreationService.Util.PayloadUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SavingServiceTest {


    @Mock
    private SavingRepo savingRepo;

    @Mock
    private AccountRepo accountRepo;

    @Mock
    private PayloadUtil payloadUtil;

    @Mock
    private NumberGenerator numberGenerator;

    @InjectMocks
    private SavingServiceImpl savingService;

    @Test
    void createSaving_shouldReturnNotFound_WhenCustomerNumberDoesNotExist() {

        String customerNumber = "1234567890";

        Savings savings = new Savings();

        when(accountRepo.findByCustomerNumber(customerNumber))
                .thenReturn(Optional.empty());

        AccountResponseDTO expectedResponse = new AccountResponseDTO();

        when(payloadUtil.statusResponse(null, 004))
                .thenReturn(expectedResponse);

        AccountResponseDTO response =
                savingService.createSaving(savings, customerNumber);

        assertNotNull(response);
        assertSame(expectedResponse, response);

        verify(accountRepo).findByCustomerNumber(customerNumber);
        verify(numberGenerator, never()).generate();
        verify(savingRepo, never()).save(any(Savings.class));
    }

    @Test
    void createSaving_shouldCreateSaving_WhenCustomerNumberExists() {

        String customerNumber = "1234567890";

        Account account = new Account();
        account.setCustomerNumber(customerNumber);

        Savings savings = new Savings();
        savings.setAccountType(AccountType.S);
        savings.setAvailableBalance(new BigDecimal("5000.00"));

        when(accountRepo.findByCustomerNumber(customerNumber))
                .thenReturn(Optional.of(account));

        when(numberGenerator.generate())
                .thenReturn("9876543210");

        when(savingRepo.existsByAccountNumber("9876543210"))
                .thenReturn(false);

        when(savingRepo.save(any(Savings.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponseDTO expectedResponse = new AccountResponseDTO();

        when(payloadUtil.statusResponse(null, 006))
                .thenReturn(expectedResponse);

        AccountResponseDTO response =
                savingService.createSaving(savings, customerNumber);

        assertNotNull(response);
        assertSame(expectedResponse, response);

        assertEquals("9876543210", savings.getAccountNumber());
        assertSame(account, savings.getAccount());

        verify(savingRepo).save(savings);
        verify(payloadUtil).statusResponse(null, 006);
    }

    @Test
    void createSaving_shouldGenerateAnotherAccountNumber_WhenAccountNumberAlreadyExists() {

        String customerNumber = "1234567890";

        Account account = new Account();
        account.setCustomerNumber(customerNumber);

        Savings savings = new Savings();

        when(accountRepo.findByCustomerNumber(customerNumber))
                .thenReturn(Optional.of(account));

        when(numberGenerator.generate())
                .thenReturn("1111111111")
                .thenReturn("2222222222");

        when(savingRepo.existsByAccountNumber("1111111111"))
                .thenReturn(true);

        when(savingRepo.existsByAccountNumber("2222222222"))
                .thenReturn(false);

        when(savingRepo.save(any(Savings.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponseDTO expectedResponse = new AccountResponseDTO();

        when(payloadUtil.statusResponse(null, 006))
                .thenReturn(expectedResponse);

        AccountResponseDTO response =
                savingService.createSaving(savings, customerNumber);

        assertNotNull(response);
        assertEquals("2222222222", savings.getAccountNumber());

        verify(numberGenerator, times(2)).generate();
        verify(savingRepo).save(savings);
        verify(savingRepo, times(2)).existsByAccountNumber(anyString());
    }
}
