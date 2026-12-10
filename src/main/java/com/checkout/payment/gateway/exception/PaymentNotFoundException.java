package com.checkout.payment.gateway.exception;

import java.util.UUID;

public class PaymentNotFoundException extends RuntimeException {

  public PaymentNotFoundException(final UUID uuid) {
    super("Payment id not found for: " + uuid);
  }
}
