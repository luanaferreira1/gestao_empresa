package com.empresa.gestao.controller;

import com.empresa.gestao.model.Cliente;
import com.empresa.gestao.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public ResponseEntity<List<Cliente>> listarTodos() {
        List<Cliente> clientes = clienteService.listarTodos();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {
        Optional<Cliente> cliente = clienteService.buscarPorId(id);
        return cliente.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> criar(@Valid @RequestBody Cliente cliente) {
        if (clienteService.existePorCpf(cliente.getCpf())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("CPF já cadastrado");
        }
        if (cliente.getEmail() != null && clienteService.existePorEmail(cliente.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email já cadastrado");
        }

        Cliente clienteSalvo = clienteService.salvar(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id,
                                       @Valid @RequestBody Cliente cliente) {
        if (!clienteService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Optional<Cliente> clienteComCpf = clienteService.listarTodos().stream()
                .filter(c -> c.getCpf().equals(cliente.getCpf()) && !c.getId().equals(id))
                .findFirst();

        if (clienteComCpf.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("CPF já cadastrado em outro cliente");
        }

        if (cliente.getEmail() != null) {
            Optional<Cliente> clienteComEmail = clienteService.listarTodos().stream()
                    .filter(c -> c.getEmail() != null &&
                            c.getEmail().equals(cliente.getEmail()) &&
                            !c.getId().equals(id))
                    .findFirst();

            if (clienteComEmail.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Email já cadastrado em outro cliente");
            }
        }

        cliente.setId(id);
        Cliente clienteAtualizado = clienteService.salvar(cliente);
        return ResponseEntity.ok(clienteAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!clienteService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        clienteService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}