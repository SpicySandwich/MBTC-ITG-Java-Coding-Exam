package com.mbtc.AccountCreationService.Service.impl;

import com.mbtc.AccountCreationService.Dto.AccountResponseDTO;
import com.mbtc.AccountCreationService.Model.entity.Account;
import com.mbtc.AccountCreationService.Model.entity.Savings;
import com.mbtc.AccountCreationService.Repository.AccountRepo;
import com.mbtc.AccountCreationService.Repository.SavingRepo;
import com.mbtc.AccountCreationService.Service.SavingService;
import com.mbtc.AccountCreationService.Util.NumberGenerator;
import com.mbtc.AccountCreationService.Util.PayloadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SavingServiceImpl implements SavingService {

    @Autowired
    private SavingRepo savingRepo;

    @Autowired
    private AccountRepo accountRepo;

    @Autowired
    private PayloadUtil payloadUtil;

    @Autowired
    private NumberGenerator numberGenerator;

    @Override
    public AccountResponseDTO createSaving(Savings savings, String customerNumber) {

        Optional<Account> accountOptional =
                accountRepo.findByCustomerNumber(customerNumber);

        if (!accountOptional.isPresent()) {
            return payloadUtil.statusResponse(null, 004);
        }

        String accountNumber;

        do {
            accountNumber = numberGenerator.generate();
        }while (savingRepo.existsByAccountNumber(accountNumber));


         savings.setAccountNumber(accountNumber);
         savings.setAccountNumber(accountNumber);
         savings.setAccount(accountOptional.get());

         savingRepo.save(savings);

         return payloadUtil.statusResponse(null,006);

    }
}
