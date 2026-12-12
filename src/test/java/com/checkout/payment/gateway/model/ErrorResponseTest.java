package com.checkout.payment.gateway.model;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ErrorResponseTest {

  @Test
  public void givenErrorResponse_withMessage_TestError_returnsCorrectToString() {
    assertTrue(new ErrorResponse("TestError").toString().contains("TestError"));
  }
}
