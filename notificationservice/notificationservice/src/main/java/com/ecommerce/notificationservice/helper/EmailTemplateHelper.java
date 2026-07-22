package com.ecommerce.notificationservice.helper;

import com.ecommerce.notificationservice.enums.NotificationTypeEnum;
import com.ecommerce.notificationservice.payload.NotificationRequest;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;

@Component
public class EmailTemplateHelper {

    public Context buildContext(NotificationRequest request) {

        Context context = new Context();

        // Common variables
        context.setVariable("customerName", request.getCustomerName());
        context.setVariable("referenceId", request.getReferenceId());

        switch (request.getNotificationType()) {

            case ORDER_CONFIRMED -> {
                context.setVariable("customerName", request.getCustomerName());
                context.setVariable("orderNumber", request.getOrderNumber());
                context.setVariable("paymentReference", request.getPaymentReference());
                context.setVariable("transactionId", request.getTransactionId());
                context.setVariable("amount", request.getAmount());
            }

            case PAYMENT_SUCCESS -> {
                context.setVariable("paymentReference", request.getPaymentReference());
                context.setVariable("transactionId", request.getTransactionId());
                context.setVariable("amount", request.getAmount());
            }

            case PAYMENT_FAILED -> {
                context.setVariable("paymentReference", request.getPaymentReference());
                context.setVariable("reason", request.getReason());
            }

            case PAYMENT_REFUNDED -> {
                context.setVariable("paymentReference", request.getPaymentReference());
                context.setVariable("amount", request.getAmount());
            }

            case ORDER_CANCELLED -> {
                context.setVariable("orderNumber", request.getOrderNumber());
            }
        }

        return context;
    }

    public String getTemplate(NotificationTypeEnum type) {

        return switch (type) {

            case ORDER_CONFIRMED -> "order-confirmed";

            case PAYMENT_SUCCESS -> "payment-success";

            case PAYMENT_FAILED -> "payment-failed";

            case PAYMENT_REFUNDED -> "payment-refunded";

            case ORDER_CANCELLED -> "order-cancelled";
        };
    }
}