package com.tecsup.services;

import com.tecsup.client.CategoriaClient;
import com.tecsup.dto.CategoriaRemoto;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CategoriaCircuitService {
    private static final Logger LOG = LoggerFactory.getLogger(CategoriaCircuitService.class);
    private final CategoriaClient cliente;

    public CategoriaCircuitService(CategoriaClient cliente) {
        this.cliente = cliente;
    }

    @Retry(name = "categoriaRetry", fallbackMethod = "categoriaFallback")
    @CircuitBreaker(name = "categoriaService")
    @Bulkhead(name = "categoriaBulkhead")
    public CategoriaRemoto obtenerCategoria(Long id) {
        LOG.info("Consultando categoria-service, id={}", id);
        return cliente.obtener(id);
    }

    public CategoriaRemoto categoriaFallback(Long id, Exception error) {
        LOG.warn("Fallback de categoría {}: {}", id, error.getClass().getSimpleName());
        return new CategoriaRemoto(id, "Categoría temporal no disponible", "FALLBACK");
    }
}
