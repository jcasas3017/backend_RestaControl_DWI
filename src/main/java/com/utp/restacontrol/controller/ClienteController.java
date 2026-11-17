package com.utp.restacontrol.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utp.restacontrol.dto.ClienteRequest;
import com.utp.restacontrol.dto.ClienteResponse;
import com.utp.restacontrol.service.ClienteService;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public List<ClienteResponse> listarClientes() {

        return clienteService.listarClientes();
    }

    @GetMapping("/{id}")
    public ClienteResponse buscarClientePorId(
            @PathVariable UUID id) {

        return clienteService.buscarClientePorId(id);
    }

    @GetMapping("/codigo/{codigo}")
    public ClienteResponse buscarClientePorCodigo(
            @PathVariable String codigo) {

        return clienteService.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> registrarCliente(
            @RequestBody ClienteRequest request) {

        ClienteResponse cliente =
                clienteService.registrarCliente(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cliente);
    }

    @PutMapping("/{id}")
    public ClienteResponse actualizarCliente(
            @PathVariable UUID id,
            @RequestBody ClienteRequest request) {

        return clienteService
                .actualizarCliente(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCliente(
            @PathVariable UUID id) {

        clienteService.eliminarCliente(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/estado")
    public ClienteResponse cambiarEstadoCliente(
            @PathVariable UUID id) {

        return clienteService.cambiarEstadoCliente(id);
    }

}

