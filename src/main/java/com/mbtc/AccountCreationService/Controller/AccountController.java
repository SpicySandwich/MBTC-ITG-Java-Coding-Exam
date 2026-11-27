package com.mbtc.AccountCreationService.Controller;


import com.mbtc.AccountCreationService.Dto.AccountResponseDTO;
import com.mbtc.AccountCreationService.Model.entity.Account;
import com.mbtc.AccountCreationService.Model.entity.Savings;
import com.mbtc.AccountCreationService.Service.AccountService;
import com.mbtc.AccountCreationService.Service.SavingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SavingService savingService;


    @PostMapping("/v1/account")
    public ResponseEntity<AccountResponseDTO> createAccount(@RequestBody Account account){
        return new ResponseEntity<>(accountService.createAccount(account), HttpStatus.CREATED);

    }

    @GetMapping("/v1/account/{customerNumber}")
    public ResponseEntity <AccountResponseDTO> findAccount(@PathVariable String customerNumber){
        return new ResponseEntity<>(accountService.findAccount(customerNumber), HttpStatus.MOVED_TEMPORARILY);
    }

    @PostMapping("/v1/account/{customerNumber}/saving")
    public ResponseEntity<AccountResponseDTO> createSaving(@RequestBody Savings savings, @PathVariable String customerNumber){
        return new ResponseEntity<>(savingService.createSaving(savings,customerNumber),HttpStatus.CREATED);
    }


}
