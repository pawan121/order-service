package com.order.dto;

public record InventoryUpdateRequest(Long productId, Integer quantity) {
}
