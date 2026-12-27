package br.dev.pedidos.resource;

import br.dev.pedidos.dto.response.OrderResponseDTO;
import br.dev.pedidos.service.OrderService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderResource {
    private final OrderService service;

    @GetMapping
    public List<OrderResponseDTO> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public OrderResponseDTO get(@PathVariable Long id) {
        return service.get(id);
    }
}
