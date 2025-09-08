package com.empresa.gestao.controller;

import com.empresa.gestao.model.Funcionario;
import com.empresa.gestao.service.FuncionarioService;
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

@WebMvcTest(FuncionarioController.class)
public class FuncionarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FuncionarioService funcionarioService;

    @Autowired
    private ObjectMapper objectMapper;

    private Funcionario funcionario;

    @BeforeEach
    void setUp() {
        funcionario = new Funcionario(
                "João Silva",
                "12345678901",
                "joao@email.com",
                new BigDecimal("3000.00"),
                "Desenvolvedor",
                LocalDate.now()
        );
        funcionario.setId(1L);
    }

    @Test
    void deveListarTodosFuncionarios() throws Exception {
        Mockito.when(funcionarioService.listarTodos())
                .thenReturn(Arrays.asList(funcionario));

        mockMvc.perform(get("/api/funcionarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("João Silva"));
    }

    @Test
    void deveBuscarFuncionarioPorId() throws Exception {
        Mockito.when(funcionarioService.buscarPorId(1L))
                .thenReturn(Optional.of(funcionario));

        mockMvc.perform(get("/api/funcionarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Silva"));
    }

    @Test
    void deveRetornarNotFoundQuandoFuncionarioNaoExiste() throws Exception {
        Mockito.when(funcionarioService.buscarPorId(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/funcionarios/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarFuncionario() throws Exception {
        Mockito.when(funcionarioService.existePorCpf(any())).thenReturn(false);
        Mockito.when(funcionarioService.existePorEmail(any())).thenReturn(false);
        Mockito.when(funcionarioService.salvar(any(Funcionario.class)))
                .thenReturn(funcionario);

        mockMvc.perform(post("/api/funcionarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(funcionario)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("João Silva"));
    }

    @Test
    void deveRetornarConflictParaCpfDuplicado() throws Exception {
        Mockito.when(funcionarioService.existePorCpf(any())).thenReturn(true);

        mockMvc.perform(post("/api/funcionarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(funcionario)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveAtualizarFuncionario() throws Exception {
        Mockito.when(funcionarioService.buscarPorId(1L))
                .thenReturn(Optional.of(funcionario));
        Mockito.when(funcionarioService.salvar(any(Funcionario.class)))
                .thenReturn(funcionario);

        mockMvc.perform(put("/api/funcionarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(funcionario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Silva"));
    }

    @Test
    void deveDeletarFuncionario() throws Exception {
        Mockito.when(funcionarioService.buscarPorId(1L))
                .thenReturn(Optional.of(funcionario));
        Mockito.doNothing().when(funcionarioService).deletar(1L);

        mockMvc.perform(delete("/api/funcionarios/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornarBadRequestParaDadosInvalidos() throws Exception {
        Funcionario funcionarioInvalido = new Funcionario();
        funcionarioInvalido.setCpf("123");

        mockMvc.perform(post("/api/funcionarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(funcionarioInvalido)))
                .andExpect(status().isBadRequest());
    }
}