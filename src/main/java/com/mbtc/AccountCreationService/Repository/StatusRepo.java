package com.mbtc.AccountCreationService.Repository;

import com.mbtc.AccountCreationService.Model.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatusRepo extends JpaRepository<Status,Long> {

    Optional<Status> findByCode(int code);
}
