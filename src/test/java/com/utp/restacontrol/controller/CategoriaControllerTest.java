package com.utp.restacontrol.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "jcasas", roles = {"ADMIN"})
public class CategoriaControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    public void testListarCategorias() throws Exception {

        System.out.println("Ejecutando test listar categorías");

        URI uri = new URI("/api/categorias");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );
    }


    @Test
    public void testListarCategoriasContenidoNoVacio() throws Exception {

        URI uri = new URI("/api/categorias");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        String contenido = result.getResponse().getContentAsString();

        // Verifica que la respuesta tenga contenido
        assertEquals(false, contenido.isEmpty());
    }

    @Test
    public void testListarCategoriasContentTypeJson() throws Exception {

        URI uri = new URI("/api/categorias");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        String contentType = result.getResponse().getContentType();

        // Verifica que la respuesta sea JSON
        assertEquals("application/json", contentType);
    }

}
