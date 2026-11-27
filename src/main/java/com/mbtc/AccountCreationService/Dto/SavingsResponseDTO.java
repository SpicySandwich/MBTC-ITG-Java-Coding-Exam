package com.mbtc.AccountCreationService.Dto;


import com.mbtc.AccountCreationService.Model.entity.AccountType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SavingsResponseDTO {

    private String accountNumber;
    private AccountType accountType;
    private BigDecimal availableBalance;
}
