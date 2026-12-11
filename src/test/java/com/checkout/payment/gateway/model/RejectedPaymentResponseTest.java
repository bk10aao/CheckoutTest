package com.checkout.payment.gateway.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RejectedPaymentResponseTest {

  @Test
  public void givenRejectedPaymentResponse_toString_includesStatusAndErrors() {
    RejectedPaymentResponse rejectedPaymentResponse = new RejectedPaymentResponse(List.of("error 1", "error 2"));
    String rejectedPaymentResponseString = rejectedPaymentResponse.toString();
    assertTrue(rejectedPaymentResponseString.contains("REJECTED"));
    assertTrue(rejectedPaymentResponseString.contains("error 1"));
    assertTrue(rejectedPaymentResponseString.contains("error 2"));
  }
}