package ru.sift.exception;

import java.util.Map;

public class ErrorResponse {
    private int statusCode;
    private String message;
    private Map<String, String> validationErrors;
    private long timestamp;

    public ErrorResponse(int statusCode, String message, long timestamp) {
        this.statusCode = statusCode;
        this.message = message;
        this.timestamp = timestamp;
    }

    public ErrorResponse(int statusCode, String message, Map<String, String> validationErrors, long timestamp) {
        this.statusCode = statusCode;
        this.message = message;
        this.validationErrors = validationErrors;
        this.timestamp = timestamp;
    }

    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Map<String, String> getValidationErrors() { return validationErrors; }
    public void setValidationErrors(Map<String, String> validationErrors) { this.validationErrors = validationErrors; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
