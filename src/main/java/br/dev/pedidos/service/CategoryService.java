package br.dev.pedidos.service;

import br.dev.pedidos.domain.Category;
import br.dev.pedidos.dto.response.CategoryResponseDTO;
import br.dev.pedidos.repository.CategoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository repository;

    public List<CategoryResponseDTO> list() {
        return repository.findAll().stream().map(CategoryResponseDTO::new).toList();
    }

    private Category find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFound(id));
    }

    public CategoryResponseDTO get(Long id) {
        return new CategoryResponseDTO(find(id));
    }
}
