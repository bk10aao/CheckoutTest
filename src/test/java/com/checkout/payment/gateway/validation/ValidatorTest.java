package com.checkout.payment.gateway.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.checkout.payment.gateway.exception.InvalidAmountException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ValidatorTest {

  private Validator validator;

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-09T00:00:00Z"), ZoneOffset.UTC);

  @BeforeEach
  public void setup() {
    this.validator = new Validator(CLOCK);
  }

  @Test
  public void whenConvertingCurrencyValueOf_null_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> validator.convertAmount(null));
  }

  @Test
  public void whenConvertingCurrencyWithoutDecimal_1_returns_1() {
    assertEquals(1, validator.convertAmount(new BigDecimal("1")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_10_point_0_returns_1000() {
    assertEquals(1000, validator.convertAmount(new BigDecimal("10.0")));
  }

  @Test
  public void whenConvertingCurrencyWithNoDecimal_1000_returns_1000() {
    assertEquals(1000, validator.convertAmount(new BigDecimal("1000")));
  }

  @Test
  public void whenConvertingCurrencyWithNoDecimal_2147483647_returns_2147483647() {
    assertEquals(2147483647, validator.convertAmount(new BigDecimal("2147483647")));
  }

  @Test
  public void whenConvertingCurrencyWithNoDecimal_2147483648_throwsInvalidAmountException() {
    assertThrows(InvalidAmountException.class, () ->
        validator.convertAmount(new BigDecimal("2147483648")));
  }

  @Test
  public void whenConvertingCurrencyWithNoDecimal_0_throwsInvalidAmountException() {
    assertThrows(InvalidAmountException.class, () ->
        validator.convertAmount(new BigDecimal("0")));
  }

  @Test
  public void whenConvertingCurrencyWithNoDecimal_minus_5_throwsInvalidAmountException() {
    assertThrows(InvalidAmountException.class, () ->
        validator.convertAmount(new BigDecimal("-5")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_zero_point_01_returns_1() {
    assertEquals(1, validator.convertAmount(new BigDecimal("0.01")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_10_point_5_returns_1050() {
    assertEquals(1050, validator.convertAmount(new BigDecimal("10.5")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_10_point_00_returns_1000() {
    assertEquals(1000, validator.convertAmount(new BigDecimal("10.00")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_10_point_504_returns_1050() {
    assertEquals(1050, validator.convertAmount(new BigDecimal("10.504")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_10_point_505_returns_1051() {
    assertEquals(1051, validator.convertAmount(new BigDecimal("10.505")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_19_point_999_returns_2000() {
    assertEquals(2000, validator.convertAmount(new BigDecimal("19.999")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_zero_point_004_throwsInvalidAmountException() {
    assertThrows(InvalidAmountException.class, () ->
        validator.convertAmount(new BigDecimal("0.004")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_minus_zero_point_50_throwsInvalidAmountException() {
    assertThrows(InvalidAmountException.class, () ->
        validator.convertAmount(new BigDecimal("-0.50")));
  }

  @Test
  public void whenConvertingCurrencyWithDecimal_21474836_point_48_throwsInvalidAmountException() {
    assertThrows(InvalidAmountException.class, () ->
        validator.convertAmount(new BigDecimal("21474836.48")));
  }

  @Test
  public void whenConvertingCurrencyWithExponent_1E_plus_3_returns_1000() {
    assertEquals(1000, validator.convertAmount(new BigDecimal("1E+3")));
  }

  @Test
  public void whenValidatingCardNumber_emptyString_returns_false() {
    assertFalse(validator.isValidCardNumber(""));
  }

  @Test
  public void whenValidatingCardNumberWithLength_13_returns_false() {
    assertFalse(validator.isValidCardNumber("1234567890123"));
  }

  @Test
  public void whenValidatingCardNumberWithLength_14_returns_true() {
    assertTrue(validator.isValidCardNumber("12345678901234"));
  }

  @Test
  public void whenValidatingCardNumberWithLength_16_returns_true() {
    assertTrue(validator.isValidCardNumber("1234567890123456"));
  }

  @Test
  public void whenValidatingCardNumberWithLength_19_returns_true() {
    assertTrue(validator.isValidCardNumber("1234567890123456789"));
  }

  @Test
  public void whenValidatingCardNumberWithLength_20_returns_false() {
    assertFalse(validator.isValidCardNumber("12345678901234567890"));
  }

  @Test
  public void whenValidatingCardNumberWithLetters_1234abcd56781234_returns_false() {
    assertFalse(validator.isValidCardNumber("1234abcd56781234"));
  }

  @Test
  public void whenValidatingCardNumberWithDashes_returns_false() {
    assertFalse(validator.isValidCardNumber("1234-5678-9012-3456"));
  }

  @Test
  public void whenValidatingCardNumberWithSpaces_returns_false() {
    assertFalse(validator.isValidCardNumber("1234 5678 9012 3456"));
  }

  @Test
  public void whenValidatingCardNumberWithTrailingSpace_returns_false() {
    assertFalse(validator.isValidCardNumber("1234567890123456 "));
  }

  @Test
  public void whenValidatingCardNumberWithAllZeros_returns_true() {
    assertTrue(validator.isValidCardNumber("0000000000000000"));
  }

  @Test
  public void givenNegativeExpiryMonth_returnsFalse() {
    assertFalse(validator.validExpiryMonth(-1));
  }

  @Test
  public void givenExpiryMonth_0_returnsFalse() {
    assertFalse(validator.validExpiryMonth(0));
  }

  @Test
  public void givenExpiryMonth_13_returnsFalse() {
    assertFalse(validator.validExpiryMonth(13));
  }

  @Test
  public void givenExpiryMonth_1_returnsTrue() {
    assertTrue(validator.validExpiryMonth(1));
  }

  @Test
  public void givenExpiryMonth_6_returnsTrue() {
    assertTrue(validator.validExpiryMonth(6));
  }

  @Test
  public void givenExpiryMonth_12_returnsTrue() {
    assertTrue(validator.validExpiryMonth(12));
  }

  @Test
  public void givenExpiryYear_2025_returnsFalse() {
    assertFalse(validator.validExpiryYear(2025));
  }

  @Test
  public void givenExpiryYear_26_returnsFalse() {
    assertFalse(validator.validExpiryYear(26));
  }

  @Test
  public void givenExpiryYear_2026_returnsTrue() {
    assertTrue(validator.validExpiryYear(2026));
  }

  @Test
  public void givenExpiryYear_2027_returnsTrue() {
    assertTrue(validator.validExpiryYear(2027));
  }

  @Test
  public void givenExpiryYear_2046_returnsTrue() {
    assertTrue(validator.validExpiryYear(2046));
  }

  @Test
  public void givenExpiryYear_2047_returnsFalse() {
    assertFalse(validator.validExpiryYear(2047));
  }

  @Test
  public void givenExpiryDate_11_2026_returnsFalse() {
    assertFalse(validator.validExpiryDate(11, 2026));
  }

  @Test
  public void givenExpiryDate_12_2026_returnsTrue() {
    assertTrue(validator.validExpiryDate(12, 2026));
  }

  @Test
  public void givenExpiryDate_1_2027_returnsTrue() {
    assertTrue(validator.validExpiryDate(1, 2027));
  }

  @Test
  public void givenExpiryDate_12_2025_returnsFalse() {
    assertFalse(validator.validExpiryDate(12, 2025));
  }

  @Test
  public void givenExpiryDate_13_2026_returnsFalse() {
    assertFalse(validator.validExpiryDate(13, 2026));
  }

  @Test
  public void givenExpiryDate_1_2147483647_returnsFalse() {
    assertFalse(validator.validExpiryDate(1, 2147483647));
  }

  @Test
  public void whenValidatingCardNumber_null_returns_false() {
    assertFalse(validator.isValidCardNumber(null));
  }

  @Test
  public void givenCurrency_GBP_returnsTrue() {
    assertTrue(validator.validCurrencyCode("GBP"));
  }

  @Test
  public void givenCurrency_USD_returnsTrue() {
    assertTrue(validator.validCurrencyCode("USD"));
  }

  @Test
  public void givenCurrency_EUR_returnsTrue() {
    assertTrue(validator.validCurrencyCode("EUR"));
  }

  @Test
  public void givenCurrency_JPY_returnsFalse() {
    assertFalse(validator.validCurrencyCode("JPY"));
  }

  @Test
  public void givenCurrency_lowercase_gbp_returnsFalse() {
    assertFalse(validator.validCurrencyCode("gbp"));
  }

  @Test
  public void givenCurrency_emptyString_returnsFalse() {
    assertFalse(validator.validCurrencyCode(""));
  }

  @Test
  public void givenCurrency_null_returnsFalse() {
    assertFalse(validator.validCurrencyCode(null));
  }

  @Test
  public void givenCurrency_trailingSpace_returnsFalse() {
    assertFalse(validator.validCurrencyCode("GBP "));
  }

  @Test
  public void givenCvv_null_returnsFalse() {
    assertFalse(validator.validCvv(null));
  }

  @Test
  public void givenCvv_emptyString_returnsFalse() {
    assertFalse(validator.validCvv(""));
  }

  @Test
  public void givenCvvWithLength_2_returnsFalse() {
    assertFalse(validator.validCvv("12"));
  }

  @Test
  public void givenCvvWithLength_3_returnsTrue() {
    assertTrue(validator.validCvv("123"));
  }

  @Test
  public void givenCvvWithLength_4_returnsTrue() {
    assertTrue(validator.validCvv("1234"));
  }

  @Test
  public void givenCvvWithLength_5_returnsFalse() {
    assertFalse(validator.validCvv("12345"));
  }

  @Test
  public void givenCvvWithLetters_12a_returnsFalse() {
    assertFalse(validator.validCvv("12a"));
  }

  @Test
  public void givenCvvWithLeadingZero_012_returnsTrue() {
    assertTrue(validator.validCvv("012"));
  }

  @Test
  public void givenCvvWithTrailingSpace_returnsFalse() {
    assertFalse(validator.validCvv("123 "));
  }
}