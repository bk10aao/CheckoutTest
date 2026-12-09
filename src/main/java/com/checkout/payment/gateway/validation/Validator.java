package com.checkout.payment.gateway.validation;

import com.checkout.payment.gateway.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Year;
import java.time.YearMonth;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class Validator {

  private static final Set<String> VALID_CURRENCIES = Set.of("GBP", "USD", "EUR");

  private final Clock clock;

  public Validator(final Clock clock) {
    this.clock = clock;
  }

  public int convertAmount(final BigDecimal amount) {
    Objects.requireNonNull(amount);
    int minorUnits;
    try {
      minorUnits = amount.scale() <= 0 ? amount.intValueExact()
          : amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).intValueExact();
    } catch (ArithmeticException e) {
      throw new InvalidAmountException("Amount is too large");
    }
    if (minorUnits <= 0) {
      throw new InvalidAmountException("Amount must be greater than 0");
    }
    return minorUnits;
  }

  public boolean isValidCardNumber(final String cardNumber) {
    return cardNumber != null && cardNumber.matches("[0-9]{14,19}");
  }

  public boolean validExpiryMonth(final int month) {
    return month >= 1 && month <= 12;
  }

  public boolean validExpiryYear(final int year) {
    int currentYear = Year.now(clock).getValue();
    return year >= currentYear && year <= currentYear + 20;
  }

  public boolean validExpiryDate(final int month, final int year) {
    return validExpiryMonth(month) && validExpiryYear(year)
        && !YearMonth.of(year, month).isBefore(YearMonth.now(clock));
  }

  public boolean validCurrencyCode(final String currencyCode) {
    return currencyCode != null && VALID_CURRENCIES.contains(currencyCode);
  }

  public boolean validCvv(final String cvv) {
    return cvv != null && cvv.matches("[0-9]{3,4}");
  }
}
