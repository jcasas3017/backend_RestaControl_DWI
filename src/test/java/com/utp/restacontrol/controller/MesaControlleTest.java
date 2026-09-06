package com.utp.restacontrol.controller;

@SpringBootTest
@AutoConfigureMockMvc
public class MesaControlleTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    public void testListarMesas() throws Exception{

        System.out.println("Ejecutando test listar mesas");

        URI uri = new URI("/api/mesas");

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
    public void testListarMesasContenidoNoVacio() throws Exception {

        URI uri = new URI("/api/mesas");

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
    public void testListarMesasContentTypeJson() throws Exception {

        URI uri = new URI("/api/mesas");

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
