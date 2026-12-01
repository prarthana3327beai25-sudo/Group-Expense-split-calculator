package com.groupsplit;

// Custom exception for invalid expense input.
public class InvalidExpenseException extends Exception {
    public InvalidExpenseException(String message) {
        super(message);
    }
}
