package com.empresa.gestao.controller;

import com.empresa.gestao.model.Cliente;
import com.empresa.gestao.model.Venda;
import com.empresa.gestao.service.VendaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VendaController.class)
public class VendaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VendaService vendaService;

    @Autowired
    private ObjectMapper objectMapper;

    private Venda venda;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("Carlos Oliveira");

        venda = new Venda(
                LocalDate.of(2024, 1, 15),
                new BigDecimal("2899.90"),
                cliente
        );
        venda.setId(1L);
    }

    @Test
    void deveListarTodasVendas() throws Exception {
        Mockito.when(vendaService.listarTodos())
                .thenReturn(Arrays.asList(venda));

        mockMvc.perform(get("/api/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].valorTotal").value(2899.90));
    }

    @Test
    void deveBuscarVendaPorId() throws Exception {
        Mockito.when(vendaService.buscarPorId(1L))
                .thenReturn(Optional.of(venda));

        mockMvc.perform(get("/api/vendas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorTotal").value(2899.90));
    }

    @Test
    void deveRetornarNotFoundQuandoVendaNaoExiste() throws Exception {
        Mockito.when(vendaService.buscarPorId(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/vendas/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarVenda() throws Exception {
        Mockito.when(vendaService.salvar(any(Venda.class)))
                .thenReturn(venda);

        mockMvc.perform(post("/api/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(venda)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorTotal").value(2899.90));
    }

    @Test
    void deveAtualizarVenda() throws Exception {
        Mockito.when(vendaService.buscarPorId(1L))
                .thenReturn(Optional.of(venda));
        Mockito.when(vendaService.salvar(any(Venda.class)))
                .thenReturn(venda);

        mockMvc.perform(put("/api/vendas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(venda)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorTotal").value(2899.90));
    }

    @Test
    void deveDeletarVenda() throws Exception {
        Mockito.when(vendaService.buscarPorId(1L))
                .thenReturn(Optional.of(venda));
        Mockito.doNothing().when(vendaService).deletar(1L);

        mockMvc.perform(delete("/api/vendas/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornarBadRequestParaDadosInvalidos() throws Exception {
        Venda vendaInvalida = new Venda();
        vendaInvalida.setValorTotal(new BigDecimal("-100"));

        mockMvc.perform(post("/api/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vendaInvalida)))
                .andExpect(status().isBadRequest());
    }
}