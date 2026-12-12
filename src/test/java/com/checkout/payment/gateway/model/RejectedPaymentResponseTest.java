package com.checkout.payment.gateway.model;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class RejectedPaymentResponseTest {

  @Test
  public void givenRejectedPaymentResponse_toString_includesStatusAndErrors() {
    RejectedPaymentResponse response = new RejectedPaymentResponse(List.of("error 1", "error 2"));
    String rejectedPaymentResponseString = response.toString();
    assertTrue(rejectedPaymentResponseString.contains("REJECTED"));
    assertTrue(rejectedPaymentResponseString.contains("error 1"));
    assertTrue(rejectedPaymentResponseString.contains("error 2"));
  }
}