package com.mbtc.AccountCreationService.Service;

import com.mbtc.AccountCreationService.Dto.AccountResponseDTO;
import com.mbtc.AccountCreationService.Model.entity.Account;

public interface AccountService {

     AccountResponseDTO createAccount(Account account);
     AccountResponseDTO findAccount(String customerNumber);


}
