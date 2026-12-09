package com.checkout.payment.gateway.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PaymentRequestValidatorTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-09T00:00:00Z"), ZoneOffset.UTC);

  private PaymentRequestValidator requestValidator;

  @BeforeEach
  public void setup() {
    this.requestValidator = new PaymentRequestValidator(new Validator(CLOCK));
  }

  @Test
  public void givenValidRequest_returnsNoErrors() {
    assertTrue(requestValidator.validate(validRequest()).isEmpty());
  }

  @Test
  public void givenEmptyRequest_returnsErrorsForAllFields() {
    List<String> errors = requestValidator.validate(new PostPaymentRequest());
    assertEquals(List.of(
        "card_number: required",
        "expiry_month: required",
        "expiry_year: required",
        "currency: required",
        "amount: required",
        "cvv: required"
    ), errors);
  }

  @Test
  public void givenEmptyCardNumber_returnsCardNumberError() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("");
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("card_number: must be 14-19 digits"), errors);
  }

  @Test
  public void givenCardNumberOfLength_20_returnsCardNumberError() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("12345678901234567890");
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("card_number: must be 14-19 digits"), errors);
  }

  @Test
  public void givenCardNumberWithLetter_returnsCardNumberError() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("123456789a0123");
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("card_number: must be 14-19 digits"), errors);
  }

  @Test
  public void givenInvalidCardNumber_returnsCardNumberError() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("1234");
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("card_number: must be 14-19 digits"), errors);
  }

  @Test
  public void givenExpiryMonth_13_returnsMonthError() {
    PostPaymentRequest request = validRequest();
    request.setExpiryMonth(13);
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("expiry_month: must be between 1 and 12"), errors);
  }

  @Test
  public void givenExpiryMonth_Negative_1_returnsMonthError() {
    PostPaymentRequest request = validRequest();
    request.setExpiryMonth(-1);
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("expiry_month: must be between 1 and 12"), errors);
  }

  @Test
  public void givenExpiryYearOfInPast_of_2025_returnsYearError() {
    PostPaymentRequest request = validRequest();
    request.setExpiryYear(2025);
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("expiry_year: must not be in the past or more than 20 years ahead"),
                errors);
  }

  @Test
  public void givenExpiryDate_11_2026_returnsCardExpiredError() {
    PostPaymentRequest request = validRequest();
    request.setExpiryYear(2026);
    request.setExpiryMonth(11);
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("expiry_date: card has expired"), errors);
  }

  @Test
  public void givenExpiryYearOf_of_3000_returnsYearError() {
    PostPaymentRequest request = validRequest();
    request.setExpiryYear(3000);
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("expiry_year: must not be in the past or more than 20 years ahead"),
                  errors);
  }

  @Test
  public void givenUnsupportedCurrency_returnsCurrencyError() {
    PostPaymentRequest request = validRequest();
    request.setCurrency("JPY");
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("currency: must be one of GBP, USD, EUR"), errors);
  }

  @Test
  public void givenAmountOf_zero_returnsAmountError() {
    PostPaymentRequest request = validRequest();
    request.setAmount(new BigDecimal("0"));
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("amount: Amount must be greater than 0"), errors);
  }

  @Test
  public void givenAmountOf_negative_42_returnsAmountError() {
    PostPaymentRequest request = validRequest();
    request.setAmount(new BigDecimal("-42"));
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("amount: Amount must be greater than 0"), errors);
  }

  @Test
  public void givenEmptyCvv_returnsCvvError() {
    PostPaymentRequest request = validRequest();
    request.setCvv("");
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("cvv: must be 3-4 digits"), errors);
  }

  @Test
  public void givenCvvOfFiveDigits_returnsCvvError() {
    PostPaymentRequest request = validRequest();
    request.setCvv("12345");
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("cvv: must be 3-4 digits"), errors);
  }

  @Test
  public void givenCvvOfTwoDigits_returnsCvvError() {
    PostPaymentRequest request = validRequest();
    request.setCvv("12");
    List<String> errors = requestValidator.validate(request);
    assertEquals(1, errors.size());
    assertEquals(List.of("cvv: must be 3-4 digits"), errors);
  }

  @Test
  public void givenMultipleInvalidFields_returnsAllErrorsInOrder() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("abc");
    request.setCurrency("JPY");
    request.setCvv("1");
    List<String> errors = requestValidator.validate(request);
    assertEquals(List.of("card_number: must be 14-19 digits",
                        "currency: must be one of GBP, USD, EUR",
                        "cvv: must be 3-4 digits"), errors);
  }

  private static PostPaymentRequest validRequest() {
    PostPaymentRequest postPaymentRequest = new PostPaymentRequest();
    postPaymentRequest.setCardNumber("2222405343248877");
    postPaymentRequest.setExpiryMonth(6);
    postPaymentRequest.setExpiryYear(2030);
    postPaymentRequest.setCurrency("GBP");
    postPaymentRequest.setAmount(new BigDecimal("10.50"));
    postPaymentRequest.setCvv("123");
    return postPaymentRequest;
  }
}