package br.dev.pedidos.dto.response;

import br.dev.pedidos.domain.User;
import jakarta.validation.constraints.Email;

public record UserResponseDTO(
        Long id,
        String name,
        String email,
        String phone) {
    public UserResponseDTO(User u) {
        this(u.getId(), u.getName(), u.getEmail(), u.getPhone());
    }
}
