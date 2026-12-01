package com.tecsup.services;

import com.tecsup.client.ClienteClient;
import com.tecsup.client.ProductoClient;
import com.tecsup.dto.ClienteRemoto;
import com.tecsup.dto.ProductoRemoto;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ConsultaRemotaPedido {
    private static final Logger LOG = LoggerFactory.getLogger(ConsultaRemotaPedido.class);
    private final ClienteClient clientes;
    private final ProductoClient productos;

    public ConsultaRemotaPedido(ClienteClient clientes, ProductoClient productos) {
        this.clientes = clientes;
        this.productos = productos;
    }

    @Retry(name = "clienteRetry", fallbackMethod = "clienteFallback")
    public ClienteRemoto cliente(Long id) {
        LOG.info("Consultando cliente-service, id={}", id);
        return clientes.obtener(id);
    }

    @CircuitBreaker(name = "productoService", fallbackMethod = "productoFallback")
    @Bulkhead(name = "productoBulkhead")
    public ProductoRemoto producto(Long id) {
        LOG.info("Consultando producto-service, id={}", id);
        return productos.obtener(id);
    }

    public ClienteRemoto clienteFallback(Long id, Exception error) {
        LOG.warn("Fallback de cliente {}: {}", id, error.getClass().getSimpleName());
        return new ClienteRemoto(id, "Cliente temporal no disponible", null);
    }

    public ProductoRemoto productoFallback(Long id, Exception error) {
        LOG.warn("Fallback de producto {}: {}", id, error.getClass().getSimpleName());
        return new ProductoRemoto(id, "Producto temporal no disponible", null);
    }
}
