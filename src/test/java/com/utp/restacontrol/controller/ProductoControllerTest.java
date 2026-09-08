package com.utp.restacontrol.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.utp.restacontrol.dto.ProductoRequest;
import com.utp.restacontrol.dto.ProductoResponse;
import com.utp.restacontrol.service.ProductoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

@WebMvcTest(ProductoController.class)
public class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductoResponse productoResponse;
    private ProductoRequest productoRequest;
    private UUID productoId;

    @BeforeEach
    void setUp() {
        productoId = UUID.randomUUID();
        productoRequest = new ProductoRequest("PROD001", "Inca Kola 500ml", "Gaseosa", new BigDecimal("5.00"), 50, 20, "unidad", true);
        productoResponse = new ProductoResponse(productoId, "PROD001", "Inca Kola 500ml", "Gaseosa", new BigDecimal("5.00"), 50, 20, "unidad", true);
    }

    @Test
    void test1_listarProductos_DebeRetornarEstado200() throws Exception {
        when(productoService.listarProductos()).thenReturn(Arrays.asList(productoResponse));
        mockMvc.perform(get("/api/productos"))
               .andExpect(status().isOk());
    }

    @Test
    void test2_listarProductos_DebeRetornarListaConElementos() throws Exception {
        when(productoService.listarProductos()).thenReturn(Arrays.asList(productoResponse));
        mockMvc.perform(get("/api/productos"))
               .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void test3_buscarProductoPorId_DebeRetornarEstado200() throws Exception {
        when(productoService.buscarProductoPorId(productoId)).thenReturn(productoResponse);
        mockMvc.perform(get("/api/productos/{id}", productoId))
               .andExpect(status().isOk());
    }

    @Test
    void test4_buscarProductoPorId_DebeRetornarDatosCorrectos() throws Exception {
        when(productoService.buscarProductoPorId(productoId)).thenReturn(productoResponse);
        mockMvc.perform(get("/api/productos/{id}", productoId))
               .andExpect(jsonPath("$.codigo").value("PROD001"));
    }

    @Test
    void test5_buscarProductoPorCodigo_DebeRetornarProducto() throws Exception {
        when(productoService.buscarPorCodigo("PROD001")).thenReturn(productoResponse);
        mockMvc.perform(get("/api/productos/codigo/{codigo}", "PROD001"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.nombre").value("Inca Kola 500ml"));
    }

    @Test
    void test6_registrarProducto_DebeRetornarEstado201() throws Exception {
        when(productoService.registrarProducto(any(ProductoRequest.class))).thenReturn(productoResponse);
        mockMvc.perform(post("/api/productos")
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(productoRequest)))
               .andExpect(status().isCreated());
    }

    @Test
    void test7_actualizarProducto_DebeRetornarProductoActualizado() throws Exception {
        when(productoService.actualizarProducto(eq(productoId), any(ProductoRequest.class))).thenReturn(productoResponse);
        mockMvc.perform(put("/api/productos/{id}", productoId)
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(productoRequest)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.codigo").value("PROD001"));
    }

    @Test
    void test8_eliminarProducto_DebeRetornarEstado204() throws Exception {
        doNothing().when(productoService).eliminarProducto(productoId);
        mockMvc.perform(delete("/api/productos/{id}", productoId))
               .andExpect(status().isNoContent());
    }
}
