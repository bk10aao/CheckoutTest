package com.checkout.payment.gateway.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PostPaymentRequestTest {

  @Test
  public void givenPostPaymentRequest_toString_showsLastFourOnly_andOmitsCvv() {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setCardNumber("1111111111112233");
    request.setCvv("456");
    String requestString = request.toString();
    assertTrue(requestString.contains("2233"));
    assertFalse(requestString.contains("1111111111112233"));
    assertFalse(requestString.contains("456"));
  }

  @Test
  public void givenNoCardNumber_toString_showsPlaceholder() {
    assertTrue(new PostPaymentRequest().toString().contains("INVALID CARD NUMBER"));
  }
}