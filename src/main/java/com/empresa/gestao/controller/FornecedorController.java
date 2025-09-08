package com.empresa.gestao.controller;

import com.empresa.gestao.model.Fornecedor;
import com.empresa.gestao.service.FornecedorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    @Autowired
    private FornecedorService fornecedorService;

    @GetMapping
    public ResponseEntity<List<Fornecedor>> listarTodos() {
        List<Fornecedor> fornecedores = fornecedorService.listarTodos();
        return ResponseEntity.ok(fornecedores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fornecedor> buscarPorId(@PathVariable Long id) {
        Optional<Fornecedor> fornecedor = fornecedorService.buscarPorId(id);
        return fornecedor.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> criar(@Valid @RequestBody Fornecedor fornecedor) {
        if (fornecedorService.existePorCnpj(fornecedor.getCnpj())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("CNPJ já cadastrado");
        }
        if (fornecedorService.existePorEmail(fornecedor.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email já cadastrado");
        }

        Fornecedor fornecedorSalvo = fornecedorService.salvar(fornecedor);
        return ResponseEntity.status(HttpStatus.CREATED).body(fornecedorSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id,
                                       @Valid @RequestBody Fornecedor fornecedor) {
        if (!fornecedorService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Optional<Fornecedor> fornecedorComCnpj = fornecedorService.listarTodos().stream()
                .filter(f -> f.getCnpj().equals(fornecedor.getCnpj()) && !f.getId().equals(id))
                .findFirst();

        if (fornecedorComCnpj.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("CNPJ já cadastrado em outro fornecedor");
        }

        Optional<Fornecedor> fornecedorComEmail = fornecedorService.listarTodos().stream()
                .filter(f -> f.getEmail().equals(fornecedor.getEmail()) && !f.getId().equals(id))
                .findFirst();

        if (fornecedorComEmail.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email já cadastrado em outro fornecedor");
        }

        fornecedor.setId(id);
        Fornecedor fornecedorAtualizado = fornecedorService.salvar(fornecedor);
        return ResponseEntity.ok(fornecedorAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!fornecedorService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        fornecedorService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}