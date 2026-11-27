package com.mbtc.AccountCreationService.Util;

import com.mbtc.AccountCreationService.Dto.AccountResponseDTO;
import com.mbtc.AccountCreationService.Model.entity.Status;
import com.mbtc.AccountCreationService.Repository.StatusRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import java.util.Optional;

@Component
@Slf4j
public class PayloadUtil {

    @Autowired
    private StatusRepo statusRepo;

    public AccountResponseDTO statusResponse(String customerNumber, int code){


        Optional<Status> statusOptional = statusRepo.findByCode(code);

        if (!statusOptional.isPresent()) {
            return AccountResponseDTO.builder()
                    .transactionStatusCode(404)
                    .transactionStatusDescription("Status not found for code: " + code)
                    .build();
        }

        Status status = statusOptional.get();

        AccountResponseDTO.AccountResponseDTOBuilder response =
                AccountResponseDTO.builder()
                        .transactionStatusCode(status.getStatusCode())
                        .transactionStatusDescription(status.getDescription());

        if (customerNumber != null && !customerNumber.trim().isEmpty()) {
            response.customerNumber(customerNumber);
        }

        return response.build();

    }





}
