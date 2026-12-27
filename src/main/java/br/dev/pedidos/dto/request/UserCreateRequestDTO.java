package br.dev.pedidos.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateRequestDTO(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 180) String email,
        @NotBlank @Size(max = 30) String phone,
        @NotBlank @Size(max = 255) String password) {
    public UserUpdateRequestDTO contact() {
        return new UserUpdateRequestDTO(name, email, phone);
    }

    @Override
    public String toString() {
        return "UserCreateRequestDTO[redacted]";
    }
}
