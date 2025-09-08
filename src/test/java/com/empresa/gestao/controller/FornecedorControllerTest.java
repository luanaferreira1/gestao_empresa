package com.empresa.gestao.controller;

import com.empresa.gestao.model.Fornecedor;
import com.empresa.gestao.service.FornecedorService;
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

@WebMvcTest(FornecedorController.class)
public class FornecedorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FornecedorService fornecedorService;

    @Autowired
    private ObjectMapper objectMapper;

    private Fornecedor fornecedor;

    @BeforeEach
    void setUp() {
        fornecedor = new Fornecedor(
                "Tech Supplies LTDA",
                "12345678000195",
                "Rua das Flores, 123",
                "11999999999",
                "contato@techsupplies.com"
        );
        fornecedor.setId(1L);
    }

    @Test
    void deveListarTodosFornecedores() throws Exception {
        Mockito.when(fornecedorService.listarTodos())
                .thenReturn(Arrays.asList(fornecedor));

        mockMvc.perform(get("/api/fornecedores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Tech Supplies LTDA"));
    }

    @Test
    void deveBuscarFornecedorPorId() throws Exception {
        Mockito.when(fornecedorService.buscarPorId(1L))
                .thenReturn(Optional.of(fornecedor));

        mockMvc.perform(get("/api/fornecedores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Tech Supplies LTDA"));
    }

    @Test
    void deveRetornarNotFoundQuandoFornecedorNaoExiste() throws Exception {
        Mockito.when(fornecedorService.buscarPorId(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/fornecedores/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarFornecedor() throws Exception {
        Mockito.when(fornecedorService.existePorCnpj(any())).thenReturn(false);
        Mockito.when(fornecedorService.existePorEmail(any())).thenReturn(false);
        Mockito.when(fornecedorService.salvar(any(Fornecedor.class)))
                .thenReturn(fornecedor);

        mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fornecedor)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Tech Supplies LTDA"));
    }

    @Test
    void deveRetornarConflictParaCnpjDuplicado() throws Exception {
        Mockito.when(fornecedorService.existePorCnpj(any())).thenReturn(true);

        mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fornecedor)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveRetornarConflictParaEmailDuplicado() throws Exception {
        Mockito.when(fornecedorService.existePorCnpj(any())).thenReturn(false);
        Mockito.when(fornecedorService.existePorEmail(any())).thenReturn(true);

        mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fornecedor)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveAtualizarFornecedor() throws Exception {
        Mockito.when(fornecedorService.buscarPorId(1L))
                .thenReturn(Optional.of(fornecedor));
        Mockito.when(fornecedorService.salvar(any(Fornecedor.class)))
                .thenReturn(fornecedor);

        mockMvc.perform(put("/api/fornecedores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fornecedor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Tech Supplies LTDA"));
    }

    @Test
    void deveDeletarFornecedor() throws Exception {
        Mockito.when(fornecedorService.buscarPorId(1L))
                .thenReturn(Optional.of(fornecedor));
        Mockito.doNothing().when(fornecedorService).deletar(1L);

        mockMvc.perform(delete("/api/fornecedores/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornarBadRequestParaDadosInvalidos() throws Exception {
        Fornecedor fornecedorInvalido = new Fornecedor();
        fornecedorInvalido.setCnpj("123");

        mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fornecedorInvalido)))
                .andExpect(status().isBadRequest());
    }
}