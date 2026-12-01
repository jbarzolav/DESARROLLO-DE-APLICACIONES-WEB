package com.tecsup.controller;
import com.tecsup.model.*;
import com.tecsup.services.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import java.util.*;
@RestController @RequestMapping("/api/productos") public class ProductoController{
    private final ProductoService service;
    private final CategoriaCircuitService categorias;
    public ProductoController(ProductoService s, CategoriaCircuitService categorias){
        service=s;
        this.categorias = categorias;
    }
    @GetMapping public List<Producto> listar(){
        return service.listar().stream().map(this::conCategoria).toList();
    }
    @org.springframework.beans.factory.annotation.Value("${lab.delay-ms:0}")
    private long demoraMs;

    @GetMapping("/{id}") public Producto obtener(@PathVariable Long id) throws InterruptedException {
        if (demoraMs > 0) {
            Thread.sleep(demoraMs);
        }
        return conCategoria(service.obtener(id));
    }
    @PostMapping public ResponseEntity<Producto> guardar(@Valid @RequestBody Producto e){
        e.setId(null);
        return ResponseEntity.status(201).body(conCategoria(service.guardar(e)));
    }
    @PutMapping("/{id}") public Producto actualizar(@PathVariable Long id,@Valid @RequestBody Producto e){
        return conCategoria(service.actualizar(id,e));
    }
    private Producto conCategoria(Producto producto) {
        if (producto.getCategoriaId() != null) {
            producto.setCategoria(categorias.obtenerCategoria(producto.getCategoriaId()));
        }
        return producto;
    }

    @DeleteMapping("/{id}") public ResponseEntity<?> eliminar(@PathVariable Long id){
        service.eliminar(id);
        return ResponseEntity.ok("Eliminado correctamente");
    }
}
