package br.dev.pedidos.dto.response;

import br.dev.pedidos.domain.Category;

public record CategoryResponseDTO(
        Long id,
        String name) {
    public CategoryResponseDTO(Category c) {
        this(c.getId(), c.getName());
    }
}
