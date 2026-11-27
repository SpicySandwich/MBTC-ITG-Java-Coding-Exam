package com.mbtc.AccountCreationService.Repository;

import com.mbtc.AccountCreationService.Model.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepo extends JpaRepository<Account, Long> {

    boolean existsByCustomerNumber(String customerNumber);
    Optional<Account> findByCustomerNumber(String customerNumber);
    boolean existsByCustomerEmail(String customerEmail);
}
