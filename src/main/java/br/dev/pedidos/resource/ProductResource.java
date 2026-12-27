package br.dev.pedidos.resource;

import br.dev.pedidos.dto.Views.*;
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
    public List<ProductView> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ProductView get(@PathVariable Long id) {
        return service.get(id);
    }
}
