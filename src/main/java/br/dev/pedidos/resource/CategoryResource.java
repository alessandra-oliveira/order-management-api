package br.dev.pedidos.resource;

import br.dev.pedidos.dto.response.CategoryResponseDTO;
import br.dev.pedidos.service.CategoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryResource {
    private final CategoryService service;

    @GetMapping
    public List<CategoryResponseDTO> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public CategoryResponseDTO get(@PathVariable Long id) {
        return service.get(id);
    }
}
