# Payment Gateway

A Spring Boot payment gateway. It validates a card payment, sends valid payments to the bank
simulator, stores the result in memory and lets you fetch a payment by id.

## Running it

1. Start the bank simulator: `docker-compose up` (listens on port 8080).
2. Start the gateway: `./gradlew bootRun` (listens on port 8090).
3. Try it in Swagger at http://localhost:8090/swagger-ui/index.html, or with curl or Postman.

The simulator decides the outcome from the last digit of the card number: an odd digit is
authorised, 2, 4, 6 or 8 is declined, and 0 makes the bank return a 503 (the gateway then
returns a 502). To see each outcome, change the last digit of the example card below.

## API

### `POST /payment`

Request fields are snake_case, as in the spec:

```json
{
  "card_number": "2222405343248871",
  "expiry_month": 12,
  "expiry_year": 2027,
  "currency": "GBP",
  "amount": 1050,
  "cvv": "123"
}
```

Response (`200`). Only the last four digits of the card number are returned, and the CVV is
never returned:

```json
{
  "id": "9c900e94-b686-4679-83c5-56676093bc88",
  "status": "Authorized",
  "cardNumberLastFour": "8871",
  "expiryMonth": 12,
  "expiryYear": 2027,
  "currency": "GBP",
  "amount": 1050
}
```

`amount` is in minor units, so `1050` is 10.50 GBP.

A card number ending in 2, 4, 6 or 8 is declined by the bank simulator:

```json
{
  "card_number": "2222405343248872",
  "expiry_month": 12,
  "expiry_year": 2027,
  "currency": "GBP",
  "amount": 1050,
  "cvv": "123"
}
```

The response is also `200`, with `"status": "Declined"`. As before, only the last four digits of
the card number are returned, and the CVV is never returned:

```json
{
  "id": "a76fcaa0-7280-41ec-b8fe-73da4125d92f",
  "status": "Declined",
  "cardNumberLastFour": "8872",
  "expiryMonth": 12,
  "expiryYear": 2027,
  "currency": "GBP",
  "amount": 1050
}
```

A card number ending in 0 makes the bank simulator return a 503, so the gateway returns a
`502 Bad Gateway`:

```json
{
  "card_number": "2222405343248870",
  "expiry_month": 12,
  "expiry_year": 2027,
  "currency": "GBP",
  "amount": 1050,
  "cvv": "123"
}
```

The response is `502` and nothing is stored:

```json
{
  "message": "Bank call failed"
}
```

### `GET /payment/{id}`

Returns the same body as the `POST` response, for a payment that was Authorized or Declined.
For example, `GET /payment/9c900e94-b686-4679-83c5-56676093bc88` returns the first payment above:

```json
{
  "id": "9c900e94-b686-4679-83c5-56676093bc88",
  "status": "Authorized",
  "cardNumberLastFour": "8871",
  "expiryMonth": 12,
  "expiryYear": 2027,
  "currency": "GBP",
  "amount": 1050
}
```

For the Declined payment above, `GET /payment/a76fcaa0-7280-41ec-b8fe-73da4125d92f` returns:

```json
{
  "id": "a76fcaa0-7280-41ec-b8fe-73da4125d92f",
  "status": "Declined",
  "cardNumberLastFour": "8872",
  "expiryMonth": 12,
  "expiryYear": 2027,
  "currency": "GBP",
  "amount": 1050
}
```

An id that is a valid UUID but not stored returns a `404 Not Found`:

`GET /payment/5b8f2c1e-3d47-4a6e-9c1b-2f7d8e4a9b10`

```json
{
  "message": "Payment id not found for: 5b8f2c1e-3d47-4a6e-9c1b-2f7d8e4a9b10"
}
```

An id that is not a UUID returns Spring's default `400`:

`GET /payment/nonexistent`

```json
{
  "timestamp": "2026-12-11T22:03:43.474+00:00",
  "status": 400,
  "error": "Bad Request",
  "path": "/payment/nonexistent"
}
```

### Status codes

| Situation                                                     | Status | Body                                                               |
|---------------------------------------------------------------|--------|--------------------------------------------------------------------|
| Authorized or Declined by the bank                            | 200    | the payment                                                        |
| Failed validation (Rejected)                                  | 400    | `{"status": "Rejected", "errors": [...]}`. The bank is not called. |
| Bank error, timeout or empty reply                            | 502    | `{"message": "Bank call failed"}`. Nothing is stored.              |
| Unknown payment id                                            | 404    | `{"message": "Payment id not found for: <id>"}`                    |
| Malformed JSON, wrong field type, or an id that is not a UUID | 400    | Spring's default error body                                        |

A Rejected response lists every problem found, for example:

```json
{
  "status": "Rejected",
  "errors": [
    "card_number: must be 14-19 digits",
    "currency: must be one of GBP, USD, EUR",
    "cvv: must be 3-4 digits"
  ]
}
```

## Design decisions

- **Flow:** `PaymentGatewayController` calls `PaymentGatewayService`, which uses
  `PaymentRequestValidator`, `BankClient` and `PaymentsRepository`. Validation always runs
  first, so a Rejected payment never reaches the bank.
- **Declined is a normal outcome,** not an error. It returns 200 and is stored, so it can be
  fetched by id in the same way as an Authorized payment.
- **Bank failures return 502, not 503,** because the gateway itself is up and its upstream
  failed. Nothing is stored, as there is no outcome to record. The client only sees a fixed
  message, never the bank's response or the exception details. The bank call has 10 second
  connect and read timeouts.
- **Two error shapes:** Rejected has `status` and `errors`, and every other error has a
  `message`.
- **Storage is in memory** (`ConcurrentHashMap`), so payments are lost on restart. Only the
  response is stored, which holds the last four digits. The full card number and the CVV are
  never stored.
- **Field names:** the request is snake_case, as in the spec and for the bank. The response
  keeps the starter's camelCase names.
- **Status values** are the exact strings `Authorized`, `Declined` and `Rejected`.

## Assumptions

- **Currencies:** only GBP, USD and EUR are accepted (the spec allows at most three). Matching
  is exact and case-sensitive, so lowercase is rejected.
- **Amount:** a whole number of minor units, as in the spec. `1050.0` is read as `1050`, but a
  fractional amount such as `10.5` is rejected. It must also be greater than 0 and no more than
  `Integer.MAX_VALUE` (2,147,483,647), as it is held as an `int`. Neither limit is in the spec.
- **Expiry:** a card is valid until the end of its expiry month, so the current month and year
  are accepted. A year in the past is rejected. A year more than 20 years ahead is also
  rejected; that limit is mine, not the spec's.
- **CVV:** 3-4 ASCII digits, kept as a `String` to allow for leading zeros.
- **Validation** reports every problem found, not just the first. Messages name the field and
  never include the submitted value.
- **Malformed JSON or a wrong field type** (for example `"expiry_month": "abc"`) returns
  Spring's default 400, not the Rejected body. The bank is not called.

## Security

- The full card number and the CVV are never logged, returned or stored.
- `toString()` on `PostPaymentRequest` and `BankPaymentRequest` prints only the last four
  digits and leaves out the CVV. Tests guard this.
- Validation messages name the field and never repeat what was submitted.

## Changes to the starter code

- Added a `Clock` bean (UTC) to `ApplicationConfiguration`, so expiry checks can be tested.

  ```java
  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }
  ```

- `PaymentsRepository`: changed `HashMap` to `ConcurrentHashMap`, so concurrent requests can
  safely add and read payments.
- `PaymentGatewayService.processPayment`: implemented. It returns the full
  `PostPaymentResponse` and not just a `UUID`.
- `PaymentGatewayController`: added `POST /payment`.
- Replaced `EventProcessingException` (thrown for an unknown id and mapped to a 404 with
  "Page not found") with `PaymentNotFoundException`, and deleted the unused class. The starter
  test `whenPaymentWithIdDoesNotExistThen404IsReturned` now expects the new message.
- Deleted `GetPaymentResponse`, which nothing used. `GET /payment/{id}` returns
  `PostPaymentResponse`.
- Added `bank.url=http://localhost:8080/payments` to `application.properties`.
- `build.gradle`: added JaCoCo. `PaymentGatewayApplication` is left out of the report.
- `PostPaymentRequest`:
  - Replaced `int cardNumberLastFour` (`card_number_last_four`) with `String cardNumber`
    (`card_number`). The spec requires the full card number in the request, and the bank needs
    it. Only the last four digits are returned or stored.
  - Changed `int amount` to `BigDecimal amount`, so a fractional amount such as `10.5` is
    rejected and not silently cut to `10` when the JSON is read.
  - Changed `int cvv` to `String cvv`, as a CVV can start with zero (`012` would become `12`)
    and the spec's length applies to characters.
  - Made expiry month and year `Integer`, so a missing value is reported as required during
    validation.
  - Added `getExpiryDate()`, which formats the month and year as `MM/YYYY` for the bank.
  - `toString()` now prints only the last four digits of the card number and leaves out the
    CVV, so neither can reach the logs.

## Testing

Run `./gradlew clean test`. The bank simulator is not needed, because the tests mock the bank.

The JaCoCo report is written to `build/reports/jacoco/test/html/index.html`. At the time of
writing it shows 100% of instructions and 100% of branches covered.

- `ValidatorTest` and `PaymentRequestValidatorTest` cover every rule and its boundaries. They
  use a fixed `Clock`, so the expiry tests do not depend on today's date.
- `PaymentGatewayControllerTest` runs the whole flow through MockMvc with `BankClient` mocked:
  Authorized, Declined, Rejected (bank never called), bank failure (502), unknown id (404),
  fetching a stored payment, malformed input (400), and a check that a response never contains
  the full card number or the CVV.
- `BankClientTest` checks the HTTP call to the bank with `MockRestServiceServer`: an authorised
  reply, a 503 and an empty reply.
- Small tests check that the `toString()` methods never print the full card number or the CVV.

## What I would add next

- **Luhn check on the card number.** The spec only asks for 14-19 numeric characters, so it was not
  added. The bank simulator also accepts numbers that fail Luhn, so adding it now
  could reject cards the simulator would accept. A real gateway would add it, so a mistyped
  number is rejected before the bank is called.

  <details>
  <summary>Sketch of the check</summary>

  ```java
  private boolean isValidLuhn(final String cardNumber) {
    int sum = 0;
    boolean doubleDigit = false;
    for (int i = cardNumber.length() - 1; i >= 0; i--) {
      int digit = cardNumber.charAt(i) - '0';
      if (doubleDigit) {
        digit *= 2;
        if (digit > 9) {
          digit -= 9;
        }
      }
      sum += digit;
      doubleDigit = !doubleDigit;
    }
    return sum % 10 == 0;
  }
  ```
  </details>

- **Persistent storage** instead of the in-memory map.
- **Encryption (HTTPS/TLS)** between the merchant, gateway and payment provider to ensure card
  details are kept secure through the entire payment process.
- **List payments** `GET /payment` to return all stored payments within the system, with the same
  body as `GET /payment/{id}`. This would ideally include the ability to page the results to improve
  user readability and interpretation. This would involve changes to:
  - `PaymentsRepository.java`:
    ```java
    public List<PostPaymentResponse> getAll() {
      return List.copyOf(payments.values());
    }
    ```
  - `PaymentGatewayService.java`:
    ```java
    public List<PostPaymentResponse> getAllPayments() {
      return paymentsRepository.getAll();
    }
    ```
  - `PaymentGatewayController.java`:
    ```java
    @GetMapping("/payment")
    public ResponseEntity<List<PostPaymentResponse>> getAllPayments() {
      return new ResponseEntity<>(paymentGatewayService.getAllPayments(), HttpStatus.OK);
    }
    ```
---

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