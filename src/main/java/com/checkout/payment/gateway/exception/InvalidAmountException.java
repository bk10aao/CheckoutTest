package com.checkout.payment.gateway.exception;

public class InvalidAmountException extends RuntimeException {

  public InvalidAmountException(final String message) {
    super(message);
  }
}
