package com.checkout.payment.gateway.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.checkout.payment.gateway.exception.BankUnavailableException;
import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.BankPaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

public class BankClientTest {

  private BankClient bankClient;
  private MockRestServiceServer server;
  private static final String URL = "http://localhost:8080/payments";

  @BeforeEach
  public void setup() {
    RestTemplate restTemplate = new RestTemplate();
    server = MockRestServiceServer.bindTo(restTemplate).build();
    bankClient = new BankClient(restTemplate, URL);
  }

  @Test
  public void givenBankReturns503_throwsBankUnavailableExceptionWithCause() {
    server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
    BankUnavailableException bankUnavailableException = assertThrows(BankUnavailableException.class,
        () -> bankClient.authorizePayment(new BankPaymentRequest("2222405343248877",
            "12/2030", "GBP", 1050, "123")));
    assertEquals("Bank call failed", bankUnavailableException.getMessage());
    assertNotNull(bankUnavailableException.getCause());
  }

  @Test
  public void givenBankReturnsEmptyBody_throwsBankUnavailableException() {
    server.expect(requestTo(URL)).andRespond(withSuccess());
    BankUnavailableException bankUnavailableException = assertThrows(BankUnavailableException.class,
        () -> bankClient.authorizePayment(new BankPaymentRequest("2222405343248877",
            "12/2030", "GBP", 1050, "123")));
    assertEquals("Bank returned empty response", bankUnavailableException.getMessage());
  }

  @Test
  public void givenBankAuthorizesPayment_returnsResponseWithAuthorizationCode() {
    String body = """
                    { "authorized": true, "authorization_code": "123-abc"}
                  """;
    server.expect(requestTo(URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    BankPaymentResponse response = bankClient.authorizePayment(
        new BankPaymentRequest("2222405343248877", "12/2030", "GBP",
            1050, "123"));
    assertTrue(response.isAuthorized());
    assertEquals("123-abc", response.getAuthorizationCode());
  }
}