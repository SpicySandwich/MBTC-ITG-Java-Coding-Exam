package com.mbtc.AccountCreationService.Model.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "account")
public class Account {

    @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;

    @Column(unique = true, nullable = false)
    private String customerNumber;

    @NotBlank(message = "Name is required field")
    @Size(max = 50, message = "Customer name must not exceed 50 characters")
    @Column(length = 50, nullable = false)
    private String customerName;

    @NotBlank(message = "Mobile is required field")
    @Size(max = 20, message = "Customer mobile must not exceed 20 characters")
    @Column(length = 20, nullable = false)
    private String customerMobile;

    @NotBlank(message = "Email is required field")
    @Email(message = "Invalid customer email format")
    @Size(max = 50, message = "Customer email must not exceed 50 characters")
    @Column(length = 50, nullable = false, unique = true)
    private String customerEmail;

    @NotBlank(message = "Address 1 is required field")
    @Size(max = 100, message = "Address 1 must not exceed 100 characters")
    @Column(length = 100, nullable = false)
    private String address1;

    @Size(max = 100, message = "Address 2 must not exceed 100 characters")
    @Column(length = 100)
    private String address2;

    @OneToMany(mappedBy = "account",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Savings> savings = new ArrayList<>();


}
