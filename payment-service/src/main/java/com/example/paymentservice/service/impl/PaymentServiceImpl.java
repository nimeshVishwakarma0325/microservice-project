package com.example.paymentservice.service.impl;

import com.example.paymentservice.dto.PaymentRequest;
import com.example.paymentservice.dto.PaymentResponse;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.event.PaymentFailedEvent;
import com.example.paymentservice.event.PaymentSuccessEvent;
import com.example.paymentservice.kafka.PaymentEventProducer;
import com.example.paymentservice.repository.PaymentRepository;
import com.example.paymentservice.service.PaymentService;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    public PaymentServiceImpl(PaymentRepository paymentRepository, PaymentEventProducer paymentEventProducer) {
        this.paymentRepository = paymentRepository;
        this.paymentEventProducer = paymentEventProducer;
    }

    @Override
    public PaymentResponse createPayment(PaymentRequest request) {

      Payment payment = new Payment(
              request.orderId(),
              request.userId(),
              request.amount(),
              "SUCCESS");

        Payment savedPayment = paymentRepository.save(payment);

        PaymentSuccessEvent paymentSuccessEvent = new PaymentSuccessEvent(
                savedPayment.getOrderId(),
                savedPayment.getId(),
                savedPayment.getAmount()
        );

        paymentEventProducer.sendPaymentSuccessEvent(paymentSuccessEvent);

        return new PaymentResponse(
                savedPayment.getId(),
                savedPayment.getOrderId(),
                savedPayment.getUserId(),
                savedPayment.getAmount(),
                savedPayment.getStatus());
    }

    @Override
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment =
                paymentRepository.findByOrderId(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Payment not found for order: "
                                                + orderId
                                )
                        );

        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getStatus()
        );
    }

    @Override
    public PaymentResponse pay(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(()->
                        new RuntimeException(   "Payment not found with ID: "
                                + paymentId));

        if(!payment.getStatus().equals("PENDING")){
            throw new RuntimeException(
                    "Payment cannot be processed. Current status: "
                            + payment.getStatus()
            );
        }

        // Customer successfully paid
        payment.setStatus("SUCCESS");

        Payment savedPayment = paymentRepository.save(payment);

        // PaymentSuccessEvent
        PaymentSuccessEvent paymentSuccessEvent = new PaymentSuccessEvent(
                savedPayment.getOrderId(),
                savedPayment.getId(),
                savedPayment.getAmount()
        );

        paymentEventProducer.sendPaymentSuccessEvent(paymentSuccessEvent);

        return convertToPaymentResponse(savedPayment);

    }

    @Override
    public PaymentResponse fail(Long paymentId) {
        Payment payment =
                paymentRepository
                        .findById(paymentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Payment not found with ID: "
                                                + paymentId
                                )
                        );

        if (!"PENDING".equals(payment.getStatus())) {

            throw new RuntimeException(
                    "Payment cannot be failed. Current status: "
                            + payment.getStatus()
            );
        }

        // Change payment status
        payment.setStatus("FAILED");

        Payment savedPayment =
                paymentRepository.save(payment);

        // Create failure event
        PaymentFailedEvent event =
                new PaymentFailedEvent(
                        savedPayment.getOrderId(),
                        savedPayment.getId(),
                        savedPayment.getAmount(),
                        "Customer payment failed"
                );

        // Send event to Kafka
        paymentEventProducer.sendPaymentFailedEvent(event);

        return convertToPaymentResponse(savedPayment);
    }

    public PaymentResponse convertToPaymentResponse(Payment payment){
        return new  PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getStatus()
        );
    }
}
