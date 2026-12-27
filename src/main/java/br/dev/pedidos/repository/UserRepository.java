package br.dev.pedidos.repository;

import br.dev.pedidos.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}
