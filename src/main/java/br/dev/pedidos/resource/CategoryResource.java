package br.dev.pedidos.resource;

import br.dev.pedidos.dto.Views.*;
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
    public List<CategoryView> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public CategoryView get(@PathVariable Long id) {
        return service.get(id);
    }
}
