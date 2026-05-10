package com.notification_service.kafka;

import com.notification_service.dto.OrderEvent;
import com.notification_service.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {


    private EmailService emailService;

    public NotificationConsumer(EmailService emailService) {
        this.emailService = emailService;
    }


    @KafkaListener(
            topics = "order-events",
            groupId = "notification-group"
    )
    public void consume(OrderEvent event) {

        System.out.println("Event Received : " + event.getEmail());
        if(event.getStatus().equals("success")) {
            emailService.sendEmail(event.getEmail(), "Your Order #ORD-48291 Has Been Successfully Placed!", "Hi Srinivas,\n" +
                    "\n" +
                    "Thank you for your purchase!\n" +
                    "\n" +
                    "Your order has been successfully placed and is being processed.\n" +
                    "\n" +
                    "Order Details:\n" +
                    "Order ID: ORD-48291\n" +
                    "Order Date: 09 May 2026\n" +
                    "Total Amount: ₹1,499.00\n" +
                    "\n" +
                    "We will notify you once your order is shipped.\n" +
                    "\n" +
                    "Thank you for shopping with us!\n" +
                    "Team PankajSirAcademy");
        }else{
            emailService.sendEmail(event.getEmail(),"Order incomplete","Please Complete the payment");
        }

        String subject = "Order Status Update";

        String body =
                "Order ID : " + event.getOrderId() +
                        "\nStatus : " + event.getStatus();


    }
}

