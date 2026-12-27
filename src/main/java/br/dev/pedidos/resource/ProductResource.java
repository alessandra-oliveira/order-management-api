package br.dev.pedidos.resource;

import br.dev.pedidos.dto.response.ProductResponseDTO;
import br.dev.pedidos.service.ProductService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductResource {
    private final ProductService service;

    @GetMapping
    public List<ProductResponseDTO> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ProductResponseDTO get(@PathVariable Long id) {
        return service.get(id);
    }
}
