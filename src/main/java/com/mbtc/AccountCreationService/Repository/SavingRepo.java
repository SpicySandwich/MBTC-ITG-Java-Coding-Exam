package com.mbtc.AccountCreationService.Repository;

import com.mbtc.AccountCreationService.Model.entity.Savings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SavingRepo extends JpaRepository<Savings, Long> {

    boolean existsByAccountNumber(String accountNumber);
}
