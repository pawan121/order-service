package com.order.service;

import com.order.controller.InventoryClient;
import com.order.dto.InventoryUpdateRequest;
import com.order.dto.OrderRequest;
import com.order.dto.OrderResponse;
import com.order.entity.Order;
import com.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import order.exception.ProductNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class OrderService {
    @Autowired
    private OrderRepository repository;
    @Autowired
    private InventoryClient inventoryClient;

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {

        // Convert OrderRequest → InventoryUpdateRequest
        InventoryUpdateRequest reserveRequest =
                new InventoryUpdateRequest(request.productId(), request.quantity());

        // Call inventory service
        ResponseEntity<String> responseEntity =
                inventoryClient.reserveInventory(reserveRequest);

        // ✅ Check confirmation from inventory service
        if (!responseEntity.getStatusCode().is2xxSuccessful()) {
            throw new ProductNotFoundException("Product not found for ID " + request.productId());
        }

        // Create order
        Order order = new Order();
        order.setProductId(request.productId());
        order.setProductName("Laptop");
        order.setQuantity(request.quantity());
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());

        Order saved = repository.save(order);

        // Since inventory service doesn't return batchIds
        return new OrderResponse(
                saved.getOrderId(),
                saved.getProductId(),
                saved.getProductName(),
                saved.getQuantity(),
                saved.getStatus(),
                Collections.emptyList(),
                "Order placed successfully. Inventory reserved."
        );
    }
}
