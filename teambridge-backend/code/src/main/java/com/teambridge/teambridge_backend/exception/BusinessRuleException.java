package com.teambridge.teambridge_backend.exception;

public class BusinessRuleException extends RuntimeException {

    private String ruleCode;

    public BusinessRuleException(String message) {
        super(message);
    }

    public BusinessRuleException(String message, String ruleCode) {
        super(message);
        this.ruleCode = ruleCode;
    }

    public String getRuleCode() {
        return ruleCode;
    }
}