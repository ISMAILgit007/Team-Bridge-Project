package com.teambridge.teambridge_backend.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException() {
        super("Vous devez être authentifié pour accéder à cette ressource");
    }

    public UnauthorizedException(String message) {
        super(message);
    }
}