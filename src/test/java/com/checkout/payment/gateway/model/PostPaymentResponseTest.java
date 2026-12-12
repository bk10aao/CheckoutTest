package com.checkout.payment.gateway.model;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.checkout.payment.gateway.enums.PaymentStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;

public class PostPaymentResponseTest {

  @Test
  public void givenAuthorizedPayment_toString_showsStatusAuthorized() {
    PostPaymentResponse response = new PostPaymentResponse();
    UUID id = UUID.randomUUID();
    response.setId(id);
    response.setStatus(PaymentStatus.AUTHORIZED);
    response.setCardNumberLastFour("1111");
    response.setExpiryMonth(10);
    response.setExpiryYear(2030);
    response.setCurrency("GBP");
    response.setAmount(1000);
    String responseString = response.toString();
    assertTrue(responseString.contains("id=" + id));
    assertTrue(responseString.contains("status=AUTHORIZED"));
    assertTrue(responseString.contains("cardNumberLastFour=1111"));
    assertTrue(responseString.contains("expiryMonth=10"));
    assertTrue(responseString.contains("expiryYear=2030"));
    assertTrue(responseString.contains("currency='GBP'"));
    assertTrue(responseString.contains("amount=1000"));
  }

  @Test
  public void givenRejectedPayment_toString_showsStatusRejected() {
    PostPaymentResponse response = new PostPaymentResponse();
    UUID id = UUID.randomUUID();
    response.setId(id);
    response.setStatus(PaymentStatus.REJECTED);
    response.setCardNumberLastFour("1112");
    response.setExpiryMonth(10);
    response.setExpiryYear(2030);
    response.setCurrency("GBP");
    response.setAmount(1000);
    String responseString = response.toString();
    assertTrue(responseString.contains("id=" + id));
    assertTrue(responseString.contains("status=REJECTED"));
    assertTrue(responseString.contains("cardNumberLastFour=1112"));
    assertTrue(responseString.contains("expiryMonth=10"));
    assertTrue(responseString.contains("expiryYear=2030"));
    assertTrue(responseString.contains("currency='GBP'"));
    assertTrue(responseString.contains("amount=1000"));
  }
}