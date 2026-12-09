package com.checkout.payment.gateway.validation;

import com.checkout.payment.gateway.exception.InvalidAmountException;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PaymentRequestValidator {

  private final Validator validator;

  public PaymentRequestValidator(final Validator validator) {
    this.validator = validator;
  }

  public List<String> validate(final PostPaymentRequest request) {
    List<String> errors = new ArrayList<>();
    validateCardNumber(request.getCardNumber(), errors);
    validateExpiry(request.getExpiryMonth(), request.getExpiryYear(), errors);
    validateCurrency(request.getCurrency(), errors);
    validateAmount(request.getAmount(), errors);
    validateCvv(request.getCvv(), errors);
    return errors;
  }

  private void validateAmount(final BigDecimal amount, final List<String> errors) {
    if (amount == null) {
      errors.add("amount: required");
      return;
    }
    try {
      validator.convertAmount(amount);
    } catch (InvalidAmountException e) {
      errors.add("amount: " + e.getMessage());
    }
  }

  private void validateCardNumber(final String cardNumber, final List<String> errors) {
    if (cardNumber == null) {
      errors.add("card_number: required");
    } else if (!validator.isValidCardNumber(cardNumber)) {
      errors.add("card_number: must be 14-19 digits");
    }
  }

  private void validateCvv(final String cvv, final List<String> errors) {
    if (cvv == null) {
      errors.add("cvv: required");
    } else if (!validator.validCvv(cvv)) {
      errors.add("cvv: must be 3-4 digits");
    }
  }

  private void validateCurrency(final String currency, final List<String> errors) {
    if (currency == null) {
      errors.add("currency: required");
    } else if (!validator.validCurrencyCode(currency)) {
      errors.add("currency: must be one of GBP, USD, EUR");
    }
  }

  private void validateExpiry(final Integer expiryMonth, final Integer expiryYear,
      final List<String> errors) {
    final boolean monthValid = expiryMonth != null && validator.validExpiryMonth(expiryMonth);
    final boolean yearValid = expiryYear != null && validator.validExpiryYear(expiryYear);
    if (expiryMonth == null) {
      errors.add("expiry_month: required");
    } else if (!monthValid) {
      errors.add("expiry_month: must be between 1 and 12");
    }
    if (expiryYear == null) {
      errors.add("expiry_year: required");
    } else if (!yearValid) {
      errors.add("expiry_year: must not be in the past or more than 20 years ahead");
    }
    if (monthValid && yearValid && !validator.validExpiryDate(expiryMonth, expiryYear)) {
      errors.add("expiry_date: card has expired");
    }
  }
}
