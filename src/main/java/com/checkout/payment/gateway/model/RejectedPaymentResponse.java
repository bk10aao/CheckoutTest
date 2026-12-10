package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.enums.PaymentStatus;
import java.util.List;

public final class RejectedPaymentResponse {

  private final PaymentStatus status;
  private final List<String> errors;

  public RejectedPaymentResponse(final List<String> errors) {
    this.status = PaymentStatus.REJECTED;
    this.errors = errors;
  }

  public PaymentStatus getStatus() {
    return status;
  }

  public List<String> getErrors() {
    return errors;
  }

  @Override
  public String toString() {
    return "RejectedPaymentResponse{" +
        "status=" + status + ", " +
        "errors=" + errors + '}';
  }
}