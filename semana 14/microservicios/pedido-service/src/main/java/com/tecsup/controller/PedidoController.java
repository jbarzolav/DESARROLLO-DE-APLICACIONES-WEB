package com.tecsup.controller;
import com.tecsup.model.*;
import com.tecsup.services.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import java.util.*;
@RestController @RequestMapping("/api/pedidos") public class PedidoController{
    private final PedidoService service;
    private final ConsultaRemotaPedido consultas;
    public PedidoController(PedidoService s, ConsultaRemotaPedido consultas){
        service=s;
        this.consultas = consultas;
    }
    @GetMapping public List<Pedido> listar(){
        return service.listar().stream().map(this::enriquecer).toList();
    }
    @GetMapping("/{id}") public Pedido obtener(@PathVariable Long id){
        return enriquecer(service.obtener(id));
    }
    @GetMapping("/por-cliente/{id}")
    public List<com.tecsup.dto.PedidoRemoto> resumenPorCliente(@PathVariable Long id) {
        return service.resumenPorCliente(id);
    }

    private Pedido enriquecer(Pedido pedido) {
        if (pedido.getIdCliente() != null) {
            pedido.setCliente(consultas.cliente(pedido.getIdCliente()));
        }
        if (pedido.getDetalles() != null) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                if (detalle.getIdProducto() != null) {
                    detalle.setProducto(consultas.producto(detalle.getIdProducto()));
                }
            }
        }
        return pedido;
    }

    @PostMapping public ResponseEntity<Pedido> guardar(@Valid @RequestBody Pedido e){
        e.setIdPedido(null);
        return ResponseEntity.status(201).body(service.guardar(e));
    }
    @PutMapping("/{id}") public Pedido actualizar(@PathVariable Long id,@Valid @RequestBody Pedido e){
        return service.actualizar(id,e);
    }
    @DeleteMapping("/{id}") public ResponseEntity<?> eliminar(@PathVariable Long id){
        service.eliminar(id);
        return ResponseEntity.ok("Eliminado correctamente");
    }
}
