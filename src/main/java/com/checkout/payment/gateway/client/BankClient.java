package com.checkout.payment.gateway.client;

import com.checkout.payment.gateway.exception.BankUnavailableException;
import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.BankPaymentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class BankClient {

  private final RestTemplate restTemplate;

  private final String bankUrl;

  public BankClient(final RestTemplate restTemplate, @Value("${bank.url}") final String bankUrl) {
    this.restTemplate = restTemplate;
    this.bankUrl = bankUrl;
  }

  public BankPaymentResponse authorizePayment(final BankPaymentRequest bankPaymentRequest) {
    BankPaymentResponse response;
    try {
      response = restTemplate.postForObject(bankUrl, bankPaymentRequest, BankPaymentResponse.class);
    } catch (RestClientException e) {
      throw new BankUnavailableException("Bank call failed", e);
    }
    if (response == null) {
      throw new BankUnavailableException("Bank returned empty response");
    }
    return response;
  }
}
