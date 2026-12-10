## Assumptions

- **Currencies:** only GBP, USD and EUR are accepted. Matching is exact and case-sensitive, 
  lowercase is rejected.
- **Amount:** the spec says the amount is an integer in minor units, but a decimal amount is also
  accepted.
  - A whole number is already in minor units: `1050` stays `1050`.
  - A number with a decimal point is in major units and is converted, rounded half-up to
    2 decimal places, for example:
    - `10.5` -> `1050`
    - `10.504` -> `1050`
    - `10.505` -> `1051`
    - `19.999` -> `2000`
  - `10` and `10.0` are different amounts: `10` is 10 minor units, but `10.0` has a decimal
    point, so it is read as major units and becomes `1000`.
  - Amounts that are zero, negative, round to zero at two decimal places (for example `0.004`) 
    or exceed `Integer.MAX_VALUE` are rejected.
- **Expiry:** a card is valid until the end of its expiry month, so the current month and year
  are accepted. A year in the past, or more than 20 years ahead, is rejected.
- **CVV:** 3-4 ASCII digits, kept as a `String` to allow for leading zeros.
- **Validation** reports every problem found, not just the first. Messages name the field and
  never include the submitted value.
- Changed HashMap in `PaymentsRepository` to `ConcurrentHashMap` to allow concurrent requests to
  safely add and read payments.
- `processPayment` implemented, returning the full `PostPaymentResponse`.
- `PaymentGatewayController`: added `POST /Payment`.
- `PaymentNotFoundException`: added ability to return exception when getting invalid paymentId, 
  updated test provided with the project `whenPaymentWithIdDoesNotExistThen404IsReturned` to reflect
  this.
- added `bank.url=http://localhost:8080/payments` to `application.properties` 

## Changes to the starter code

- Added a `Clock` bean (UTC) to `ApplicationConfiguration`, so expiry checks can be tested.

  ```java
  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }
  ```

- `PostPaymentRequest`:
  - Replaced `int cardNumberLastFour` (`card_number_last_four`) with `String cardNumber`
    (`card_number`). The spec requires the full card number in the request, and the bank needs
    it. Only the last four digits are returned or stored, so masking belongs on the response.
  - Changed `int amount` to `BigDecimal amount`, so decimal amounts can be accepted and
    converted correctly.
  - Changed `int cvv` to `String cvv`, as CVV can start with zero (`012` would become
    `12`) and the spec's length applies to characters.
  - Made expiry month and year `Integer`, so a missing value is reported as required during 
  validation.
  - Removed `cvv` from `toString()` so it can never reach the logs.
  - Masked the card number with `obfuscatedCardNumber()`: every digit except the last 
  four becomes `*`.

# Instructions for candidates

This is the Java version of the Payment Gateway challenge. If you haven't already read this [README.md](https://github.com/cko-recruitment/) on the details of this exercise, please do so now.

## Requirements
- JDK 17
- Docker

## Template structure

src/ - A skeleton SpringBoot Application

test/ - Some simple JUnit tests

imposters/ - contains the bank simulator configuration. Don't change this

.editorconfig - don't change this. It ensures a consistent set of rules for submissions when reformatting code

docker-compose.yml - configures the bank simulator


## API Documentation
For documentation openAPI is included, and it can be found under the following url: **http://localhost:8090/swagger-ui/index.html**

**Feel free to change the structure of the solution, use a different library etc.**

