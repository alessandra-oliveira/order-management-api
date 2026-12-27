package br.dev.pedidos.dto.response;

import br.dev.pedidos.domain.OrderItem;
import java.math.BigDecimal;

public record OrderItemResponseDTO(
        ProductResponseDTO product,
        int quantity,
        BigDecimal price,
        BigDecimal subTotal) {
    public OrderItemResponseDTO(OrderItem item) {
        this(new ProductResponseDTO(item.getId().getProduct()), item.getQuantity(),
             item.getPrice(), item.getSubTotal());
    }
}
