package br.dev.pedidos.service;

import br.dev.pedidos.domain.Product;
import br.dev.pedidos.dto.response.ProductResponseDTO;
import br.dev.pedidos.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository repository;

    public List<ProductResponseDTO> list() {
        return repository.findAll().stream().map(ProductResponseDTO::new).toList();
    }

    private Product find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFound(id));
    }

    public ProductResponseDTO get(Long id) {
        return new ProductResponseDTO(find(id));
    }
}
