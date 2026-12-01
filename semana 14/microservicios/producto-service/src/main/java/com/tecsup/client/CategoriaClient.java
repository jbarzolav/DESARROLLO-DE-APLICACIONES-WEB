package com.tecsup.client;

import com.tecsup.dto.CategoriaRemoto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "categoria-remota", url = "${lab.categoria-url}")
public interface CategoriaClient {
    @GetMapping("/api/categorias/{id}")
    CategoriaRemoto obtener(@PathVariable("id") Long id);
}
