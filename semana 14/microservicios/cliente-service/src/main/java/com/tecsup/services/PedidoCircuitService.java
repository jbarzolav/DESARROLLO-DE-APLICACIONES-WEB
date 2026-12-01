package com.tecsup.services;

import com.tecsup.client.PedidoClient;
import com.tecsup.dto.PedidoRemoto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PedidoCircuitService {
    private static final Logger LOG = LoggerFactory.getLogger(PedidoCircuitService.class);
    private final PedidoClient pedidos;

    public PedidoCircuitService(PedidoClient pedidos) {
        this.pedidos = pedidos;
    }

    @CircuitBreaker(name = "pedidoService", fallbackMethod = "pedidoFallback")
    public Resultado consultar(Long clienteId) {
        return new Resultado(pedidos.obtener(clienteId), true);
    }

    public Resultado pedidoFallback(Long clienteId, Exception error) {
        LOG.warn("Fallback de pedidos para cliente {}: {}", clienteId, error.getClass().getSimpleName());
        return new Resultado(List.of(), false);
    }

    public record Resultado(List<PedidoRemoto> pedidos, boolean disponible) {}
}
