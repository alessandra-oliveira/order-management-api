package br.dev.pedidos.service;

public class NotFound extends RuntimeException {
    public NotFound(Long id) {
        super("Registro não encontrado para o ID " + id);
    }
}
