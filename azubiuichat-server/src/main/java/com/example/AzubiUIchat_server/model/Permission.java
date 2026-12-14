package com.example.AzubiUIchat_server.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Permission {
    NOTHING, READ, WRITE, MODERATE;

    public boolean includes(Permission required) {
        return this.ordinal() >= required.ordinal();
    }

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static Permission fromJson(String value) {
        return Permission.valueOf(value.toUpperCase());
    }
}