package com.empresa.gestao.controller;

import com.empresa.gestao.model.Cliente;
import com.empresa.gestao.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
public class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClienteService clienteService;

    @Autowired
    private ObjectMapper objectMapper;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente(
                "Carlos Oliveira",
                "11122233344",
                "carlos@email.com",
                "11977777777",
                "Rua das Palmeiras, 456"
        );
        cliente.setId(1L);
    }

    @Test
    void deveListarTodosClientes() throws Exception {
        Mockito.when(clienteService.listarTodos())
                .thenReturn(Arrays.asList(cliente));

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Carlos Oliveira"));
    }

    @Test
    void deveBuscarClientePorId() throws Exception {
        Mockito.when(clienteService.buscarPorId(1L))
                .thenReturn(Optional.of(cliente));

        mockMvc.perform(get("/api/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carlos Oliveira"));
    }

    @Test
    void deveRetornarNotFoundQuandoClienteNaoExiste() throws Exception {
        Mockito.when(clienteService.buscarPorId(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/clientes/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarCliente() throws Exception {
        Mockito.when(clienteService.existePorCpf(any())).thenReturn(false);
        Mockito.when(clienteService.existePorEmail(any())).thenReturn(false);
        Mockito.when(clienteService.salvar(any(Cliente.class)))
                .thenReturn(cliente);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Carlos Oliveira"));
    }

    @Test
    void deveRetornarConflictParaCpfDuplicado() throws Exception {
        Mockito.when(clienteService.existePorCpf(any())).thenReturn(true);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveRetornarConflictParaEmailDuplicado() throws Exception {
        Mockito.when(clienteService.existePorCpf(any())).thenReturn(false);
        Mockito.when(clienteService.existePorEmail(any())).thenReturn(true);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveAtualizarCliente() throws Exception {
        Mockito.when(clienteService.buscarPorId(1L))
                .thenReturn(Optional.of(cliente));
        Mockito.when(clienteService.salvar(any(Cliente.class)))
                .thenReturn(cliente);

        mockMvc.perform(put("/api/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carlos Oliveira"));
    }

    @Test
    void deveDeletarCliente() throws Exception {
        Mockito.when(clienteService.buscarPorId(1L))
                .thenReturn(Optional.of(cliente));
        Mockito.doNothing().when(clienteService).deletar(1L);

        mockMvc.perform(delete("/api/clientes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornarBadRequestParaDadosInvalidos() throws Exception {
        Cliente clienteInvalido = new Cliente();
        clienteInvalido.setCpf("123");

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteInvalido)))
                .andExpect(status().isBadRequest());
    }
}