package br.dev.pedidos.domain;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import lombok.*;
import java.util.*;

@Entity
@Table(name = "tb_user")
@Getter
@Setter
@NoArgsConstructor
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    private String phone;

    @JsonIgnore
    @Column(name = "password_hash")
    private String password;

    @OneToMany(mappedBy = "client")
    @Setter(AccessLevel.NONE)
    private List<Order> orders = new ArrayList<>();

    public User(Long id, String name, String email, String phone, String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = passwordHash;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof User that && getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        // Mantém a posição no Set mesmo quando o banco atribui o ID.
        return User.class.hashCode();
    }
}
