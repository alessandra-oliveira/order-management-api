package br.dev.pedidos.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;
import java.util.*;

@Entity
@Table(name = "tb_category")
@Getter
@Setter
@NoArgsConstructor
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @ManyToMany(mappedBy = "categories")
    @Setter(AccessLevel.NONE)
    private Set<Product> products = new LinkedHashSet<>();

    public Category(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof Category that && getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        // Mantém a posição no Set mesmo quando o banco atribui o ID.
        return Category.class.hashCode();
    }
}
