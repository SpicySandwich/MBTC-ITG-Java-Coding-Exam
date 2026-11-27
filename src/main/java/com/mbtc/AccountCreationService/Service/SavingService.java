package com.mbtc.AccountCreationService.Service;

import com.mbtc.AccountCreationService.Dto.AccountResponseDTO;
import com.mbtc.AccountCreationService.Model.entity.Savings;


public interface SavingService {

    AccountResponseDTO createSaving(Savings savings, String customerNumber);
}
