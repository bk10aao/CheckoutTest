package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BankPaymentResponse {

  private boolean authorized;
  private String authorizationCode;

  public BankPaymentResponse(@JsonProperty("authorized") boolean authorized,
      @JsonProperty("authorization_code") String authorizationCode) {
    this.authorized = authorized;
    this.authorizationCode = authorizationCode;
  }

  public boolean isAuthorized() {
    return authorized;
  }

  public String getAuthorizationCode() {
    return authorizationCode;
  }
}
