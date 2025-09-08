package com.empresa.gestao.controller;

import com.empresa.gestao.model.Funcionario;
import com.empresa.gestao.service.FuncionarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/funcionarios")
public class FuncionarioController {

    @Autowired
    private FuncionarioService funcionarioService;

    @GetMapping
    public ResponseEntity<List<Funcionario>> listarTodos() {
        List<Funcionario> funcionarios = funcionarioService.listarTodos();
        return ResponseEntity.ok(funcionarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Funcionario> buscarPorId(@PathVariable Long id) {
        Optional<Funcionario> funcionario = funcionarioService.buscarPorId(id);
        return funcionario.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> criar(@Valid @RequestBody Funcionario funcionario) {
        if (funcionarioService.existePorCpf(funcionario.getCpf())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("CPF já cadastrado");
        }
        if (funcionarioService.existePorEmail(funcionario.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email já cadastrado");
        }

        Funcionario funcionarioSalvo = funcionarioService.salvar(funcionario);
        return ResponseEntity.status(HttpStatus.CREATED).body(funcionarioSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id,
                                       @Valid @RequestBody Funcionario funcionario) {
        if (!funcionarioService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Optional<Funcionario> funcionarioComCpf = funcionarioService.listarTodos().stream()
                .filter(f -> f.getCpf().equals(funcionario.getCpf()) && !f.getId().equals(id))
                .findFirst();

        if (funcionarioComCpf.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("CPF já cadastrado em outro funcionário");
        }

        Optional<Funcionario> funcionarioComEmail = funcionarioService.listarTodos().stream()
                .filter(f -> f.getEmail().equals(funcionario.getEmail()) && !f.getId().equals(id))
                .findFirst();

        if (funcionarioComEmail.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email já cadastrado em outro funcionário");
        }

        funcionario.setId(id);
        Funcionario funcionarioAtualizado = funcionarioService.salvar(funcionario);
        return ResponseEntity.ok(funcionarioAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!funcionarioService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        funcionarioService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}