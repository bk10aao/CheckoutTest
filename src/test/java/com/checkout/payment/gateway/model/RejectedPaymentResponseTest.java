package com.checkout.payment.gateway.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RejectedPaymentResponseTest {

  @Test
  public void givenRejectedPaymentResponse_toString_includesStatusAndErrors() {
    RejectedPaymentResponse request = new RejectedPaymentResponse(List.of("error 1", "error 2"));
    String requestString = request.toString();
    assertTrue(requestString.contains("REJECTED"));
    assertTrue(requestString.contains("error 1"));
    assertTrue(requestString.contains("error 2"));
  }
}