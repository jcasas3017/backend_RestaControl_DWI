package com.utp.restacontrol.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utp.restacontrol.dto.CategoriaRequest;
import com.utp.restacontrol.dto.CategoriaResponse;
import com.utp.restacontrol.service.CategoriaService;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public List<CategoriaResponse> listarCategorias() {

        return categoriaService.listarCategorias();
    }

    @GetMapping("/{id}")
    public CategoriaResponse buscarCategoriaPorId(
            @PathVariable UUID id) {

        return categoriaService.buscarCategoriaPorId(id);
    }
    
    @GetMapping("/codigo/{codigo}")
    public CategoriaResponse buscarCategoriaPorCodigo(
            @PathVariable String codigo) {

        return categoriaService.buscarPorCodigo(codigo);
    }
    @PostMapping
    public ResponseEntity<CategoriaResponse> registrarCategoria(
            @RequestBody CategoriaRequest request) {

        CategoriaResponse categoria =
                categoriaService.registrarCategoria(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categoria);
    }

    @PutMapping("/{id}")
    public CategoriaResponse actualizarCategoria(
            @PathVariable UUID id,
            @RequestBody CategoriaRequest request) {

        return categoriaService
                .actualizarCategoria(id, request);
    }
}
