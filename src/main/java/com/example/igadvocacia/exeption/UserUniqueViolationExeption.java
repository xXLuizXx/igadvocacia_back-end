package com.example.igadvocacia.exeption;

public class UserUniqueViolationExeption extends RuntimeException {

    public UserUniqueViolationExeption(String message) {
        super(message);
    }
}
