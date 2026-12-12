package com.checkout.payment.gateway.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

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
  public void givenNoCardNumber_toString_returnsInvalidCardNumber() {
    assertTrue(new PostPaymentRequest().toString().contains("INVALID CARD NUMBER"));
  }

  @Test
  public void givenCardNumber_lessThanFourCharacters_toString_returnsInvalidCardNumber() {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setCardNumber("123");
    assertTrue(request.toString().contains("INVALID CARD NUMBER"));
  }
}