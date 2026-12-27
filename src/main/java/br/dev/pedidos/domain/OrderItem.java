package br.dev.pedidos.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_order_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private OrderItemPK id;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    public OrderItem(Order order, Product product, int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("Quantidade inválida");
        this.id = new OrderItemPK(order, product);
        this.quantity = quantity;
        // Preserva o preço negociado mesmo que o catálogo mude.
        this.price = product.getPrice();
    }

    public BigDecimal getSubTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof OrderItem that && getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        // Mantém a posição no Set mesmo quando o banco atribui o ID.
        return OrderItem.class.hashCode();
    }
}
