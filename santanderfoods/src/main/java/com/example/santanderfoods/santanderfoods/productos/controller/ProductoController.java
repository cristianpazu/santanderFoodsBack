package com.example.santanderfoods.santanderfoods.productos.controller;

import com.example.santanderfoods.santanderfoods.productos.entidades.dto.ProductoRequestDTO;
import com.example.santanderfoods.santanderfoods.productos.entidades.dto.ProductoResponseDTO;
import com.example.santanderfoods.santanderfoods.productos.service.ProductoService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@CrossOrigin(origins = "*")
@AllArgsConstructor
@RequestMapping("/producto")
public class ProductoController {


    ProductoService productosService;


    @PostMapping("/registrar/productos")
    @PreAuthorize("hasAuthority('PRODUCTOS_CREAR')")
    public ResponseEntity<ProductoResponseDTO> registrarProducto(@RequestBody ProductoRequestDTO productos){
        return ResponseEntity.ok(productosService.registrarProducto(productos));
    }


    @GetMapping("/listar/productos/{id}")
    @PreAuthorize("hasAuthority('PRODUCTOS_CONSULTAR')")
    public ResponseEntity<List<ProductoResponseDTO>> listarMesas(@PathVariable Integer id){
        return ResponseEntity.ok(productosService.consultarProductos(id));

    }

    @GetMapping("/consultar/producto/{id}")
    @PreAuthorize("hasAuthority('PRODUCTOS_CONSULTAR')")
    public ResponseEntity<ProductoResponseDTO> consultarProductoId(@PathVariable Integer id){
        return ResponseEntity.ok(productosService.consultarProductoId(id));

    }
}
