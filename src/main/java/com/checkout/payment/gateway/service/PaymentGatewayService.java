package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.client.BankClient;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.PaymentNotFoundException;
import com.checkout.payment.gateway.exception.PaymentRejectedException;
import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.BankPaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import com.checkout.payment.gateway.validation.PaymentRequestValidator;
import com.checkout.payment.gateway.validation.Validator;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentGatewayService {

  private static final Logger LOG = LoggerFactory.getLogger(PaymentGatewayService.class);

  private final BankClient client;
  private final PaymentsRepository paymentsRepository;
  private final PaymentRequestValidator paymentRequestValidator;
  private final Validator validator;

  public PaymentGatewayService(final PaymentsRepository paymentsRepository,
      PaymentRequestValidator paymentRequestValidator, Validator validator, BankClient client) {
    this.paymentsRepository = paymentsRepository;
    this.paymentRequestValidator = paymentRequestValidator;
    this.validator = validator;
    this.client = client;
  }

  public PostPaymentResponse getPaymentById(final UUID id) {
    LOG.debug("Requesting access to to payment with ID {}", id);
    return paymentsRepository.get(id).orElseThrow(() -> new PaymentNotFoundException(id));
  }

  public PostPaymentResponse processPayment(final PostPaymentRequest paymentRequest) {
    List<String> processingErrors = paymentRequestValidator.validate(paymentRequest);
    if (!processingErrors.isEmpty()) {
      throw new PaymentRejectedException(processingErrors);
    }
    int amount = validator.convertAmount(paymentRequest.getAmount());
    String cardNumber = paymentRequest.getCardNumber();
    BankPaymentResponse response = client.authorizePayment(
        new BankPaymentRequest(cardNumber,
                                paymentRequest.getExpiryDate(),
                                paymentRequest.getCurrency(),
                                amount,
                                paymentRequest.getCvv()));
    PaymentStatus paymentStatus = response.isAuthorized() ? PaymentStatus.AUTHORIZED
                                                          : PaymentStatus.DECLINED;
    PostPaymentResponse postPaymentResponse = buildPaymentResponse(paymentRequest,
                                                                    paymentStatus,
                                                                    amount);
    paymentsRepository.add(postPaymentResponse);
    return postPaymentResponse;
  }

  private PostPaymentResponse buildPaymentResponse(final PostPaymentRequest paymentRequest,
                                                    final PaymentStatus paymentStatus,
                                                    final int amount) {
    String cardNumber = paymentRequest.getCardNumber();
    PostPaymentResponse paymentResponse = new PostPaymentResponse();
    paymentResponse.setId(UUID.randomUUID());
    paymentResponse.setStatus(paymentStatus);
    paymentResponse.setCardNumberLastFour(cardNumber.substring(cardNumber.length() - 4));
    paymentResponse.setExpiryMonth(paymentRequest.getExpiryMonth());
    paymentResponse.setExpiryYear(paymentRequest.getExpiryYear());
    paymentResponse.setCurrency(paymentRequest.getCurrency());
    paymentResponse.setAmount(amount);
    return paymentResponse;
  }
}
