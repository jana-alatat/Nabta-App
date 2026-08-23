package com.nabta.app.model;

// Mirrors the backend's error shape: { "message": "..." }
public class ApiError {
    private String message;

    public String getMessage() { return message; }
}
