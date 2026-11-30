package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.enums.OrderStatusEnum;
import com.ecommerce.orderservice.enums.PaymentStatusEnum;
import com.ecommerce.orderservice.payload.CheckoutRequest;
import com.ecommerce.orderservice.payload.OrderRequest;
import com.ecommerce.orderservice.payload.OrderResponse;
import com.ecommerce.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place-order")
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest orderRequest){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getDetails();
        OrderResponse orderResponse = orderService.placeOrder(orderRequest, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.getOrderById(orderId));
    }


    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                orderService.getOrdersByUser(userId));
    }


    @GetMapping("all-orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getDetails();
        String role = authentication.getAuthorities()
                      .stream()
                      .findFirst()
                      .orElseThrow()
                      .getAuthority();
        return ResponseEntity.ok(
                orderService.getAllOrders(userId,role));
    }


    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.cancelOrder(orderId));
    }


    @PutMapping("/{orderId}/order-status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam("orderStatus") OrderStatusEnum orderStatus) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(orderId, orderStatus));
    }


    @PutMapping("/{orderId}/payment-status")
    public ResponseEntity<OrderResponse> updatePaymentStatus(
            @PathVariable Long orderId,
            @RequestParam("paymentStatus") PaymentStatusEnum paymentStatus) {

        return ResponseEntity.ok(
                orderService.updatePaymentStatus(orderId, paymentStatus));
    }

    @PutMapping("/{orderId}/cancel-after-refund")
    public ResponseEntity<OrderResponse> cancelAfterRefund(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.cancelAfterRefund(orderId));
    }

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<?> initiatePayment(
            @PathVariable Long orderId,
            @Valid @RequestBody CheckoutRequest checkoutRequest) {

        return ResponseEntity.ok(
                orderService.initiatePayment(
                        orderId,
                        checkoutRequest.getPaymentMethod()
                )
        );
    }
}
