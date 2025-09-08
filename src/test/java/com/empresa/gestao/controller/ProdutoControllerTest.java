package com.empresa.gestao.controller;

import com.empresa.gestao.model.Produto;
import com.empresa.gestao.service.ProdutoService;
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
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProdutoController.class)
public class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProdutoService produtoService;

    @Autowired
    private ObjectMapper objectMapper;

    private Produto produto;

    @BeforeEach
    void setUp() {
        produto = new Produto(
                "Notebook Dell",
                "Notebook Dell Inspiron 15, 8GB RAM, 256GB SSD",
                new BigDecimal("2899.90"),
                15,
                "Informática"
        );
        produto.setId(1L);
    }

    @Test
    void deveListarTodosProdutos() throws Exception {
        Mockito.when(produtoService.listarTodos())
                .thenReturn(Arrays.asList(produto));

        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Notebook Dell"));
    }

    @Test
    void deveBuscarProdutoPorId() throws Exception {
        Mockito.when(produtoService.buscarPorId(1L))
                .thenReturn(Optional.of(produto));

        mockMvc.perform(get("/api/produtos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Notebook Dell"));
    }

    @Test
    void deveRetornarNotFoundQuandoProdutoNaoExiste() throws Exception {
        Mockito.when(produtoService.buscarPorId(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/produtos/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarProduto() throws Exception {
        Mockito.when(produtoService.existePorNome(any())).thenReturn(false);
        Mockito.when(produtoService.salvar(any(Produto.class)))
                .thenReturn(produto);

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Notebook Dell"));
    }

    @Test
    void deveRetornarConflictParaNomeDuplicado() throws Exception {
        Mockito.when(produtoService.existePorNome(any())).thenReturn(true);

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produto)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveAtualizarProduto() throws Exception {
        Mockito.when(produtoService.buscarPorId(1L))
                .thenReturn(Optional.of(produto));
        Mockito.when(produtoService.salvar(any(Produto.class)))
                .thenReturn(produto);

        mockMvc.perform(put("/api/produtos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Notebook Dell"));
    }

    @Test
    void deveDeletarProduto() throws Exception {
        Mockito.when(produtoService.buscarPorId(1L))
                .thenReturn(Optional.of(produto));
        Mockito.doNothing().when(produtoService).deletar(1L);

        mockMvc.perform(delete("/api/produtos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornarBadRequestParaDadosInvalidos() throws Exception {
        Produto produtoInvalido = new Produto();
        produtoInvalido.setPreco(new BigDecimal("-100"));

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produtoInvalido)))
                .andExpect(status().isBadRequest());
    }
}