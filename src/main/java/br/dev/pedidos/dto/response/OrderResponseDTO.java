package br.dev.pedidos.dto.response;

import br.dev.pedidos.domain.Order;
import br.dev.pedidos.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponseDTO(
        Long id,
        Instant moment,
        OrderStatus orderStatus,
        UserResponseDTO client,
        List<OrderItemResponseDTO> items,
        PaymentResponseDTO payment,
        BigDecimal total) {
    public OrderResponseDTO(Order o) {
        this(o.getId(), o.getMoment(), o.getOrderStatus(), new UserResponseDTO(o.getClient()),
             o.getItems().stream().map(OrderItemResponseDTO::new).toList(),
             o.getPayment() == null ? null : new PaymentResponseDTO(o.getPayment().getId(), o.getPayment().getMoment()),
             o.getTotal());
    }
}
