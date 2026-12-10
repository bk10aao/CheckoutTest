package com.checkout.payment.gateway.exception;

public class EventProcessingException extends RuntimeException {

  public EventProcessingException(final String message) {
    super(message);
  }
}
