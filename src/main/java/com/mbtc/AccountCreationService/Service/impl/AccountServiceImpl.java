package com.mbtc.AccountCreationService.Service.impl;


import com.mbtc.AccountCreationService.Dto.AccountResponseDTO;
import com.mbtc.AccountCreationService.Dto.SavingsResponseDTO;
import com.mbtc.AccountCreationService.Model.entity.Account;
import com.mbtc.AccountCreationService.Repository.AccountRepo;
import com.mbtc.AccountCreationService.Service.AccountService;
import com.mbtc.AccountCreationService.Util.NumberGenerator;
import com.mbtc.AccountCreationService.Util.PayloadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountRepo accountRepo;

    @Autowired
    private NumberGenerator numberGenerator;

    @Autowired
    private PayloadUtil payloadUtil;


    @Override
    public AccountResponseDTO createAccount(Account account) {

        if (accountRepo.existsByCustomerEmail(account.getCustomerEmail())) {
            return payloadUtil.statusResponse(null, 002);
        }

        String customerNumber;

        do {
            customerNumber = numberGenerator.generate();
        } while (accountRepo.existsByCustomerNumber(customerNumber));

        account.setCustomerNumber(customerNumber);

        Account savedAccount =  accountRepo.save(account);
        return payloadUtil.statusResponse(savedAccount.getCustomerNumber(),001);
    }

    @Override
    public AccountResponseDTO findAccount(String customerNumber) {

        Optional<Account> accountOptional =
                accountRepo.findByCustomerNumber(customerNumber);

        if (!accountOptional.isPresent()) {
            AccountResponseDTO statusResponse =  payloadUtil.statusResponse(null, 004);

            AccountResponseDTO response = new AccountResponseDTO();

            response.setTransactionStatusCode(statusResponse.getTransactionStatusCode());
            response.setTransactionStatusDescription(statusResponse.getTransactionStatusDescription());

            return response;
        }


        Account account = accountOptional.get();

        AccountResponseDTO response = new AccountResponseDTO();

        response.setCustomerNumber(account.getCustomerNumber());
        response.setCustomerName(account.getCustomerName());
        response.setCustomerMobile(account.getCustomerMobile());
        response.setCustomerEmail(account.getCustomerEmail());
        response.setAddress1(account.getAddress1());
        response.setAddress2(account.getAddress2());

        List<SavingsResponseDTO> savingsList = account.getSavings()
                .stream()
                .map(savings -> {
                    SavingsResponseDTO dto = new SavingsResponseDTO();
                    dto.setAccountNumber(savings.getAccountNumber());
                    dto.setAccountType(savings.getAccountType());
                    dto.setAvailableBalance(savings.getAvailableBalance());
                    return dto;
                })
                .collect(Collectors.toList());

        response.setSavings(savingsList);

        AccountResponseDTO status =  payloadUtil.statusResponse(null,003);
        response.setTransactionStatusCode(status.getTransactionStatusCode());
        response.setTransactionStatusDescription(status.getTransactionStatusDescription());

        return response;
    }
}
