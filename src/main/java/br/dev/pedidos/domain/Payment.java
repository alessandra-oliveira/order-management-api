package br.dev.pedidos.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "tb_payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;
    @Column(nullable = false)
    private Instant moment;
    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "order_id")
    private Order order;

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof Payment that && getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        // Mantém a posição no Set mesmo quando o banco atribui o ID.
        return Payment.class.hashCode();
    }
}
