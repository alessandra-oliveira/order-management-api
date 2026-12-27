package br.dev.pedidos.dto.response;

import br.dev.pedidos.domain.Product;
import java.math.BigDecimal;
import java.util.List;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String imgUrl,
        List<CategoryResponseDTO> categories) {
    public ProductResponseDTO(Product p) {
        this(p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getImgUrl(),
            p.getCategories().stream().map(CategoryResponseDTO::new).toList());
    }
}
