package com.utp.restacontrol.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "jcasas", roles = {"ADMIN"})
public class ClienteControllerTest {

    @Autowired
    MockMvc mockMvc;


    @Test
    public void testListarClientes() throws Exception {

        URI uri = new URI("/api/clientes");

        MvcResult result =
                mockMvc.perform(
                    MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON)
                ).andReturn();


        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );
    }


    @Test
    public void testListarClientesContenidoNoVacio() throws Exception {

        URI uri = new URI("/api/clientes");

        MvcResult result =
                mockMvc.perform(
                    MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON)
                ).andReturn();


        String contenido =
                result.getResponse().getContentAsString();


        assertEquals(
                false,
                contenido.isEmpty()
        );
    }


    @Test
    public void testBuscarClientePorCodigoExistente() throws Exception {

        URI uri =
                new URI("/api/clientes/codigo/CLI001");


        MvcResult result =
                mockMvc.perform(
                    MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON)
                ).andReturn();


        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );
    }


    @Test
    public void testRegistrarClienteCorrectamente() throws Exception {

        String json = """
                {
                    "codigo": "CLI003",
                    "nombres": "Maria",
                    "apellidos": "Lopez",
                    "documento": "87654321",
                    "telefono": "988888888",
                    "email": "maria@gmail.com",
                    "direccion": "Arequipa"
                }
                """;


        URI uri = new URI("/api/clientes");


        MvcResult result =
                mockMvc.perform(
                    MockMvcRequestBuilders
                        .post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
                ).andReturn();


        assertEquals(
                HttpStatus.CREATED.value(),
                result.getResponse().getStatus()
        );
    }


    @Test
    public void testActualizarClienteCorrectamente() throws Exception {

        URI uriLista =
                new URI("/api/clientes");


        MvcResult lista =
                mockMvc.perform(
                    MockMvcRequestBuilders
                        .get(uriLista)
                        .accept(MediaType.APPLICATION_JSON)
                ).andReturn();


        String contenido =
                lista.getResponse().getContentAsString();


        String id =
                contenido
                .split("\"id\":\"")[1]
                .split("\"")[0];


        String json = """
                {
                    "codigo": "CLI001",
                    "nombres": "Juan Actualizado",
                    "apellidos": "Perez",
                    "documento": "12345678",
                    "telefono": "999111222",
                    "email": "juan2@gmail.com",
                    "direccion": "Lima"
                }
                """;


        URI uri =
                new URI("/api/clientes/" + id);


        MvcResult result =
                mockMvc.perform(
                    MockMvcRequestBuilders
                        .put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
                ).andReturn();


        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );
    }

}

