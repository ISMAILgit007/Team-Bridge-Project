package com.teambridge.teambridge_backend.exception;

public class EmailAlreadyExistsException extends RuntimeException {

    private String email;

    public EmailAlreadyExistsException(String email) {
        super(String.format("L'email '%s' est déjà utilisé", email));
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}