package com.utp.restacontrol.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.utp.restacontrol.dto.ClienteRequest;
import com.utp.restacontrol.dto.ClienteResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;

@Service
public class ClienteService {

    private final List<ClienteResponse> clientes = new ArrayList<>();


    public ClienteService() {

        clientes.add(
            new ClienteResponse(
                UUID.randomUUID(),
                "CLI001",
                "Juan",
                "Perez",
                "12345678",
                "999999999",
                "juan@gmail.com",
                "Lima",
                true
            )
        );
    }


    public List<ClienteResponse> listarClientes() {

        return clientes;
    }


    public ClienteResponse buscarClientePorId(UUID id) {

        return clientes.stream()
                .filter(cliente -> cliente.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Cliente no encontrado"
                    )
                );
    }


    public ClienteResponse buscarPorCodigo(String codigo) {

        return clientes.stream()
                .filter(cliente ->
                    cliente.codigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Cliente no encontrado con código: " + codigo
                    )
                );
    }


    public ClienteResponse registrarCliente(
            ClienteRequest request) {


        ClienteResponse cliente = new ClienteResponse(
                UUID.randomUUID(),
                request.codigo(),
                request.nombres(),
                request.apellidos(),
                request.documento(),
                request.telefono(),
                request.email(),
                request.direccion(),
                true
        );


        clientes.add(cliente);

        return cliente;
    }


    public ClienteResponse actualizarCliente(
            UUID id,
            ClienteRequest request) {


        ClienteResponse actual =
                buscarClientePorId(id);


        int posicion = clientes.indexOf(actual);


        ClienteResponse actualizado =
                new ClienteResponse(
                    id,
                    request.codigo(),
                    request.nombres(),
                    request.apellidos(),
                    request.documento(),
                    request.telefono(),
                    request.email(),
                    request.direccion(),
                    true
                );


        clientes.set(posicion, actualizado);

        return actualizado;
    }


    public void eliminarCliente(UUID id) {

        ClienteResponse cliente =
                buscarClientePorId(id);

        clientes.remove(cliente);
    }
}

