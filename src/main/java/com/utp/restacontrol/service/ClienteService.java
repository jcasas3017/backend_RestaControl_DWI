package com.utp.restacontrol.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import com.utp.restacontrol.dto.ClienteRequest;
import com.utp.restacontrol.dto.ClienteResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.model.Cliente;
import com.utp.restacontrol.repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final EntityManager entityManager;

    public ClienteService(
            ClienteRepository clienteRepository,
            EntityManager entityManager) {

        this.clienteRepository = clienteRepository;
        this.entityManager = entityManager;
    }

    private ClienteResponse convertirRespuesta(Cliente cliente) {

        return new ClienteResponse(
                cliente.getId(),
                cliente.getCodigo(),
                cliente.getNombres(),
                cliente.getApellidos(),
                cliente.getDocumento(),
                cliente.getTelefono(),
                cliente.getEmail(),
                cliente.getDireccion(),
                cliente.getActivo()
        );
    }

    public List<ClienteResponse> listarClientes() {

        return clienteRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public ClienteResponse buscarClientePorId(UUID id) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Cliente no encontrado"
                        )
                );

        return convertirRespuesta(cliente);
    }

    public ClienteResponse buscarPorCodigo(String codigo) {

        Cliente cliente = clienteRepository
                .findByCodigoIgnoreCase(codigo)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Cliente no encontrado con código: " + codigo
                        )
                );

        return convertirRespuesta(cliente);
    }

    @Transactional
    public ClienteResponse registrarCliente(
            ClienteRequest request) {

        Cliente cliente = new Cliente();

        cliente.setNombres(request.nombres());
        cliente.setApellidos(request.apellidos());
        cliente.setDocumento(request.documento());
        cliente.setTelefono(request.telefono());
        cliente.setEmail(request.email());
        cliente.setDireccion(request.direccion());
        cliente.setActivo(true);

        Cliente guardado =
                clienteRepository.saveAndFlush(cliente);

        entityManager.refresh(guardado);

        return convertirRespuesta(guardado);
    }

    @Transactional
    public ClienteResponse actualizarCliente(
            UUID id,
            ClienteRequest request) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Cliente no encontrado"
                        )
                );

        cliente.setNombres(request.nombres());
        cliente.setApellidos(request.apellidos());
        cliente.setDocumento(request.documento());
        cliente.setTelefono(request.telefono());
        cliente.setEmail(request.email());
        cliente.setDireccion(request.direccion());

        Cliente actualizado =
                clienteRepository.saveAndFlush(cliente);

        entityManager.refresh(actualizado);

        return convertirRespuesta(actualizado);
    }

    @Transactional
    public void eliminarCliente(UUID id) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Cliente no encontrado"
                        )
                );

        clienteRepository.delete(cliente);
    }

        @Transactional
        public ClienteResponse cambiarEstadoCliente(UUID id) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Cliente no encontrado"
                        )
                );

        // Alternar entre activo e inactivo
        cliente.setActivo(
                !Boolean.TRUE.equals(cliente.getActivo())
        );

        Cliente actualizado = clienteRepository.save(cliente);

        return convertirRespuesta(actualizado);
        }

}
