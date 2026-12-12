package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BankPaymentRequest {

  @JsonProperty("card_number")
  private final String cardNumber;
  @JsonProperty("expiry_date")
  private final String expiryDate;
  private final String currency;
  private final String cvv;
  private final int amount;

  public BankPaymentRequest(final String cardNumber, final String expiryDate, final String currency,
                            final int amount, final String cvv) {
    this.cardNumber = cardNumber;
    this.expiryDate = expiryDate;
    this.currency = currency;
    this.amount = amount;
    this.cvv = cvv;
  }

  public int getAmount() {
    return amount;
  }

  public String getCardNumber() {
    return cardNumber;
  }

  public String getCurrency() {
    return currency;
  }

  public String getCvv() {
    return cvv;
  }

  public String getExpiryDate() {
    return expiryDate;
  }

  @Override
  public String toString() {
    return "BankPaymentRequest{" +
        "amount=" + amount +
        ", currency='" + currency + '\'' +
        ", expiryDate='" + expiryDate + '\'' +
        ", cardNumberLastFour=" + obfuscateCardNumber() +
        '}';
  }

  private String obfuscateCardNumber() {
    if (cardNumber == null || cardNumber.length() < 4) {
      return "INVALID CARD NUMBER";
    }
    return cardNumber.substring(cardNumber.length() - 4);
  }
}
