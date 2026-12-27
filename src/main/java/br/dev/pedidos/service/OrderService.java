package br.dev.pedidos.service;

import br.dev.pedidos.domain.Order;
import br.dev.pedidos.dto.response.OrderResponseDTO;
import br.dev.pedidos.repository.OrderRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository repository;

    public List<OrderResponseDTO> list() {
        return repository.findAll().stream().map(OrderResponseDTO::new).toList();
    }

    private Order find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFound(id));
    }

    public OrderResponseDTO get(Long id) {
        return new OrderResponseDTO(find(id));
    }
}
