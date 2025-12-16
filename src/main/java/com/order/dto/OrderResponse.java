package com.order.dto;

import java.util.List;

public record OrderResponse(
        Long orderId,
        Long productId,
        String productName,
        Integer quantity,
        String status,
        List<Long> reservedFromBatchIds,
        String message
) {
}
