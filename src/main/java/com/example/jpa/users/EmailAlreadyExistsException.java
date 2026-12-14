package com.example.jpa.users;

public class EmailAlreadyExistsException extends RuntimeException {
  public EmailAlreadyExistsException(String email) {
    super("Email already exists: " + email);
  }
}