package br.dev.pedidos.repository;

import br.dev.pedidos.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {}
