package com.mbtc.AccountCreationService.Model.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum AccountType {

    S("Savings"),
    C("Checking");

    private final String description;

    AccountType(String description) {
        this.description = description;
    }

    @JsonValue
    public String getDescription() {
        return description;
    }

    @JsonCreator
    public static AccountType fromValue(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        for (AccountType type : values()) {
            if (type.description.equalsIgnoreCase(value.trim())
                    || type.name().equalsIgnoreCase(value.trim())) {
                return type;
            }
        }

        throw new IllegalArgumentException("Invalid account type: " + value);
    }
}
