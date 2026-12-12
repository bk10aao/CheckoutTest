package com.checkout.payment.gateway.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ErrorResponseTest {

  @Test
  public void givenErrorResponse_withMessage_TestError_returnsCorrectToString() {
    assertTrue(new ErrorResponse("TestError").toString().contains("TestError"));
  }
}
