package io.github.luizfernandofonseca.igadvocacia.exeption;

public class InvalidPasswordException extends RuntimeException {

    public InvalidPasswordException(String message) {
        super(message);
    }
}
