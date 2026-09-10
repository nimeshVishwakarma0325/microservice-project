package com.example.paymentservice.kafka;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.event.StockReservedEvent;
import com.example.paymentservice.repository.PaymentRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventConsumer {

    private final PaymentRepository paymentRepository;

    public PaymentEventConsumer(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @KafkaListener(
            topics = "stock-reserved",
            groupId = "payment-service-group",
            containerFactory = "paymentStockReservedKafkaListenerContainerFactory"
    )
    public void consumeStockReservedEvent(StockReservedEvent stockReservedEvent){

        System.out.println("=================================");
        System.out.println(">>> StockReservedEvent received!");

        System.out.println(
                "Order ID: " + stockReservedEvent.orderId()
        );

        System.out.println(
                "User ID: " + stockReservedEvent.userId()
        );

        System.out.println(
                "Total Amount: " + stockReservedEvent.totalAmount()
        );

        System.out.println("=================================");

        if(paymentRepository.findByOrderId(stockReservedEvent.orderId()).isPresent()){
            System.out.println(
                    ">>> Payment already exists for Order ID: "
                            + stockReservedEvent.orderId()
            );

            return;
        }

        Payment payment = new Payment(
                stockReservedEvent.orderId(),
                stockReservedEvent.userId(),
                stockReservedEvent.totalAmount(),
                "PENDING"
        );

        Payment savedPayment =
                paymentRepository.save(payment);

        System.out.println(
                ">>> Payment created successfully!"
        );

        System.out.println(
                "Payment ID: " + savedPayment.getId()
        );

        System.out.println(
                "Payment Status: " + savedPayment.getStatus()
        );

        System.out.println("=================================");

    }


}
