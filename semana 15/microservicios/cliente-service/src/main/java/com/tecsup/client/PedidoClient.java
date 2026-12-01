package com.tecsup.client;

import com.tecsup.dto.PedidoRemoto;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "pedido-remoto", url = "${lab.pedido-url}")
public interface PedidoClient {
    @GetMapping("/api/pedidos/por-cliente/{id}")
    List<PedidoRemoto> obtener(@PathVariable("id") Long id);
}
