package com.checkout.payment.gateway.exception;

public class InvalidCardNumberException extends RuntimeException {

  public InvalidCardNumberException(String message) {
    super(message);
  }

  public InvalidCardNumberException(String message, Throwable cause) {
    super(message, cause);
  }
}
