package com.checkout.payment.gateway.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class BankPaymentRequestTest {

  @Test
  public void givenBankPaymentRequest_toString_showsLastFourOnly_andOmitsCvv() {
    BankPaymentRequest request = new BankPaymentRequest(
        "1111111111112233",
        "10/2030",
        "GBP",
        42,
        "123"
    );
    String requestString = request.toString();
    assertTrue(requestString.contains("2233"));
    assertFalse(requestString.contains("1111111111112233"));
    assertTrue(requestString.contains("10/2030"));
    assertTrue(requestString.contains("GBP"));
    assertTrue(requestString.contains("42"));
    assertFalse(requestString.contains("123"));
  }

  @Test
  public void givenNoCardNumber_toString_returnsInvalidCardNumber() {
    assertTrue(new BankPaymentRequest(null,
        "10/2030",
        "GBP",
        42,
        "123").toString().contains("INVALID CARD NUMBER"));
  }

  @Test
  public void givenCardNumber_lessThanFourCharacters_toString_returnsInvalidCardNumber() {
    assertTrue(new BankPaymentRequest("123",
        "10/2030",
        "GBP",
        42,
        "123").toString().contains("INVALID CARD NUMBER"));
  }
}