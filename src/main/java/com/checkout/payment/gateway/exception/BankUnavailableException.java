package com.checkout.payment.gateway.exception;

public class BankUnavailableException extends RuntimeException {

  public BankUnavailableException(final String message) {
    super(message);
  }

  public BankUnavailableException(final String message, final Throwable cause) {
    super(message, cause);
  }
}