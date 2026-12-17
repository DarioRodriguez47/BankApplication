package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;


@SpringBootTest
@AutoConfigureMockMvc
public class sampleTest {

	private ClientService clientService = mock(ClientService.class);
	private ClientController clientController = new ClientController(clientService);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createClientTest() {
        // Arrange
        ClientDto newClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        ClientDto createdClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        when(clientService.create(newClient)).thenReturn(createdClient);

        // Act
        ResponseEntity<ClientDto> response = clientController.create(newClient);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdClient, response.getBody());
    }

    // F5 pruebas unitarias entidad - dominio client
    @Test
    void clientEntityTest(){
        Client client = new Client();

        // Act
        client.setName("Lenin Rodriguez");
        client.setDni("0984936732");
        client.setAge(30);
        client.setPassword("1234");
        client.setActive(true);

        // Assert
        assertEquals("Lenin Rodriguez", client.getName());
        assertEquals("0984936732", client.getDni());
        assertEquals(30, client.getAge());
        assertEquals("1234", client.getPassword());
        assertTrue(client.isActive());


    }

    //F6 Pruebas de integracion de controller,service,repository y H2
    @Test
    void createAndGetClientIntegrationTest() throws Exception{

        //Arrange
     ClientDto newClientDto = new ClientDto(
            null,
            "0984936732",
            "Lenin Rodriguez",
            "1234",
            "M",
            30,
            "Quito",
            "0987778788",
            true
        );

        //Act - Crea cliente
        String response = mockMvc.perform(post("/api/clients")
        .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(newClientDto))).andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Lenin Rodriguez"))
            .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readValue(response, ClientDto.class).getId();

        //consultar por id
        mockMvc.perform(get("/api/clients/" + id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.dni").value("0984936732"))
            .andExpect(jsonPath("$.active").value(true));

        }

        @Test
        void getClientNotFoundtest() throws Exception{
            mockMvc.perform(get("/api/clients/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        }
}
