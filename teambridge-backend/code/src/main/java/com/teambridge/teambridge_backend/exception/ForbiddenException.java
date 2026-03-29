package com.teambridge.teambridge_backend.exception;

public class ForbiddenException extends RuntimeException {

    public ForbiddenException() {
        super("Vous n'avez pas les droits nécessaires pour accéder à cette ressource");
    }

    public ForbiddenException(String message) {
        super(message);
    }
}