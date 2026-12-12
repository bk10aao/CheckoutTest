package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BankPaymentResponse {

  private final boolean authorized;
  private final String authorizationCode;

  public BankPaymentResponse(@JsonProperty("authorized") final boolean authorized,
      @JsonProperty("authorization_code") final String authorizationCode) {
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
