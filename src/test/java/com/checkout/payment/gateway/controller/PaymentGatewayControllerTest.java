package com.checkout.payment.gateway.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.checkout.payment.gateway.client.BankClient;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.BankUnavailableException;
import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.BankPaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.Year;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayControllerTest {

  @MockBean
  private BankClient bankClient;

  @Autowired
  private MockMvc mvc;

  @Autowired
  PaymentsRepository paymentsRepository;

  @Test
  void whenPaymentWithIdExistThenCorrectPaymentIsReturned() throws Exception {
    PostPaymentResponse payment = new PostPaymentResponse();
    payment.setId(UUID.randomUUID());
    payment.setAmount(10);
    payment.setCurrency("USD");
    payment.setStatus(PaymentStatus.AUTHORIZED);
    payment.setExpiryMonth(12);
    payment.setExpiryYear(2024);
    payment.setCardNumberLastFour("4321");

    paymentsRepository.add(payment);

    mvc.perform(MockMvcRequestBuilders.get("/payment/" + payment.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status")
            .value(payment.getStatus().getName()))
        .andExpect(jsonPath("$.cardNumberLastFour")
            .value(payment.getCardNumberLastFour()))
        .andExpect(jsonPath("$.expiryMonth")
            .value(payment.getExpiryMonth()))
        .andExpect(jsonPath("$.expiryYear")
            .value(payment.getExpiryYear()))
        .andExpect(jsonPath("$.currency")
            .value(payment.getCurrency()))
        .andExpect(jsonPath("$.amount")
            .value(payment.getAmount()));
  }

  @Test
  void whenPaymentWithIdDoesNotExistThen404IsReturned() throws Exception {
    UUID id = UUID.randomUUID();
    mvc.perform(MockMvcRequestBuilders.get("/payment/" + id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message")
            .value("Payment id not found for: " + id));
  }

  @Test
  public void givenValidRequest_whenBankAuthorizesRequest_returns200ResponseWithCorrectBody()
      throws Exception {
    when(bankClient.authorizePayment(any())).thenReturn(
        new BankPaymentResponse(true, "code"));
    int expectedExpiryYear = Year.now().getValue() + 1;
    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(validJson()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andExpect(jsonPath("$.cardNumberLastFour").value("2345"))
        .andExpect(jsonPath("$.amount").value(1050))
        .andExpect(jsonPath("$.expiryMonth").value(12))
        .andExpect(jsonPath("$.expiryYear").value(expectedExpiryYear))
        .andExpect(jsonPath("$.currency").value("GBP"));
    ArgumentCaptor<BankPaymentRequest> sent = ArgumentCaptor.forClass(BankPaymentRequest.class);
    verify(bankClient).authorizePayment(sent.capture());
    assertEquals("2222405343242345", sent.getValue().getCardNumber());
    assertEquals("12/" + expectedExpiryYear, sent.getValue().getExpiryDate());
    assertEquals("GBP", sent.getValue().getCurrency());
    assertEquals(1050, sent.getValue().getAmount());
    assertEquals("123", sent.getValue().getCvv());
  }

  @Test
  public void givenEmptyJsonObject_returns400Rejected_withRequiredErrors_andBankIsNeverCalled()
      throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("Rejected"))
        .andExpect(jsonPath("$.errors", hasItem("card_number: required")))
        .andExpect(jsonPath("$.errors", hasItem("expiry_month: required")))
        .andExpect(jsonPath("$.errors", hasItem("expiry_year: required")))
        .andExpect(jsonPath("$.errors", hasItem("currency: required")))
        .andExpect(jsonPath("$.errors", hasItem("amount: required")))
        .andExpect(jsonPath("$.errors", hasItem("cvv: required")));
    verifyNoInteractions(bankClient);
  }

  @Test
  public void givenMalformedJson_returns400_andBankIsNeverCalled() throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"card_number\": \"2222405343242345\", \"expiry_month\": 12,"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(bankClient);
  }

  @Test
  public void givenBankUnavailable_returns502WithMessage() throws Exception {
    when(bankClient.authorizePayment(any()))
        .thenThrow(new BankUnavailableException("Bank call failed"));
    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(validJson()))
        .andExpect(status().isBadGateway())
        .andExpect(jsonPath("$.message").value("Bank call failed"));
  }

  @Test
  public void givenAuthorizedPayment_whenGetById_returnsSamePayment() throws Exception {
    when(bankClient.authorizePayment(any())).thenReturn(new BankPaymentResponse(true, "code"));
    String body = mvc.perform(MockMvcRequestBuilders.post("/payment")
        .contentType(MediaType.APPLICATION_JSON)
        .content(validJson()))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
    String id = JsonPath.read(body, "$.id");
    mvc.perform(MockMvcRequestBuilders.get("/payment/" + id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andExpect(content().string(body));
  }

  @Test
  public void givenDeclinedPayment_whenGetById_returnsDeclinedPayment() throws Exception {
    when(bankClient.authorizePayment(any())).thenReturn(new BankPaymentResponse(false, "code"));
    String body = mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(validJson()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Declined"))
        .andReturn().getResponse().getContentAsString();
    String id = JsonPath.read(body, "$.id");
    mvc.perform(MockMvcRequestBuilders.get("/payment/" + id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Declined"))
        .andExpect(content().string(body));
  }

  @Test
  public void givenFractionalAmount_10_point_50_returns400Rejected_andBankIsNeverCalled()
      throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJsonWithAmount_10_point_50()))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("Rejected"))
        .andExpect(jsonPath("$.errors", hasItem("amount: Amount must be a whole number")));
    verifyNoInteractions(bankClient);
  }

  @Test
  public void givenAmount_1050_point_0_returns200WithAmount1050() throws Exception {
    when(bankClient.authorizePayment(any())).thenReturn(new BankPaymentResponse(true, "code"));
    int expectedExpiryYear = Year.now().getValue() + 1;
    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(validJsonWithAmount_1050_point_0()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andExpect(jsonPath("$.cardNumberLastFour").value("2345"))
        .andExpect(jsonPath("$.amount").value(1050))
        .andExpect(jsonPath("$.expiryMonth").value(12))
        .andExpect(jsonPath("$.expiryYear").value(expectedExpiryYear))
        .andExpect(jsonPath("$.currency").value("GBP"));
  }

  @Test
  public void givenAuthorizedPayment_responseNeverContainsFullCardNumberOrCvv() throws Exception {
    when(bankClient.authorizePayment(any())).thenReturn(
        new BankPaymentResponse(true, "code"));
    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(validJson()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.card_number").doesNotExist())
        .andExpect(jsonPath("$.cvv").doesNotExist())
        .andExpect(content().string(not(containsString("2222405343242345"))));
  }

  @Test
  public void givenWrongFieldType_returns400_andBankIsNeverCalled() throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidFieldTypeJson_expiry_month()))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(bankClient);
  }

  @Test
  public void givenNonUuidPaymentId_returns400_andBankIsNeverCalled() throws Exception {
    mvc.perform(MockMvcRequestBuilders.get("/payment/not-a-uuid"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(bankClient);
  }

  private static String validJson() {
    int year = Year.now().getValue() + 1;
    return """
      {"card_number": "2222405343242345", "expiry_month": 12, "expiry_year": %d,
       "currency": "GBP", "amount": 1050, "cvv": "123"}
      """.formatted(year);
  }

  private static String invalidJsonWithAmount_10_point_50() {
    int year = Year.now().getValue() + 1;
    return """
      {"card_number": "2222405343242345", "expiry_month": 12, "expiry_year": %d,
       "currency": "GBP", "amount": 10.50, "cvv": "123"}
      """.formatted(year);
  }

  private static String validJsonWithAmount_1050_point_0() {
    int year = Year.now().getValue() + 1;
    return """
      {"card_number": "2222405343242345", "expiry_month": 12, "expiry_year": %d,
       "currency": "GBP", "amount": 1050.0, "cvv": "123"}
      """.formatted(year);
  }

  private static String invalidFieldTypeJson_expiry_month() {
    int year = Year.now().getValue() + 1;
    return """
      {"card_number": "2222405343242345", "expiry_month": "abc", "expiry_year": %d,
       "currency": "GBP", "amount": 1050, "cvv": "123"}
      """.formatted(year);
  }
}
