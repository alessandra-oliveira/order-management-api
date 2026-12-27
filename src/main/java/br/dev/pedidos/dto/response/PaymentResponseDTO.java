package br.dev.pedidos.dto.response;

import java.time.Instant;

public record PaymentResponseDTO(
        Long id,
        Instant moment) {}
