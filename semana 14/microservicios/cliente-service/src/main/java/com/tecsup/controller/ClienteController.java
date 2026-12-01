package com.tecsup.controller;
import com.tecsup.model.*;
import com.tecsup.services.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import java.util.*;
@RestController @RequestMapping("/api/clientes") public class ClienteController{
    private final ClienteService service;
    private final PedidoCircuitService pedidos;
    public ClienteController(ClienteService s, PedidoCircuitService pedidos){
        service=s;
        this.pedidos = pedidos;
    }
    @GetMapping public List<Cliente> listar(){
        return service.listar();
    }
    @org.springframework.beans.factory.annotation.Value("${lab.delay-ms:0}")
    private long demoraMs;

    @GetMapping("/{id}") public Cliente obtener(@PathVariable Long id) throws InterruptedException {
        if (demoraMs > 0) {
            Thread.sleep(demoraMs);
        }
        return service.obtener(id);
    }
    @GetMapping("/{id}/pedidos")
    public PedidoCircuitService.Resultado pedidos(@PathVariable Long id) {
        service.obtener(id);
        return pedidos.consultar(id);
    }

    @PostMapping public ResponseEntity<Cliente> guardar(@Valid @RequestBody Cliente e){
        e.setId(null);
        return ResponseEntity.status(201).body(service.guardar(e));
    }
    @PutMapping("/{id}") public Cliente actualizar(@PathVariable Long id,@Valid @RequestBody Cliente e){
        return service.actualizar(id,e);
    }
    @DeleteMapping("/{id}") public ResponseEntity<?> eliminar(@PathVariable Long id){
        service.eliminar(id);
        return ResponseEntity.ok("Eliminado correctamente");
    }
}
