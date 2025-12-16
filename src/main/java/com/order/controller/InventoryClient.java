package com.order.controller;

import com.order.dto.InventoryUpdateRequest;
import lombok.RequiredArgsConstructor;
import order.exception.ProductNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class InventoryClient {
    @Autowired
    private RestTemplate restTemplate;

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    public ResponseEntity<String> reserveInventory(InventoryUpdateRequest request) {
        ResponseEntity<String> responseEntity = null;
        try {
            responseEntity = restTemplate.postForEntity(
                    inventoryServiceUrl + "/inventory/update",
                    request,
                    String.class
            );
        } catch (HttpClientErrorException e) {

          throw new ProductNotFoundException("Product not found for ID " + request.productId());
        }
        return responseEntity;
    }
}
