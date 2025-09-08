package com.empresa.gestao.service;

import com.empresa.gestao.model.Fornecedor;
import com.empresa.gestao.repository.FornecedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FornecedorService {

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Transactional(readOnly = true)
    public List<Fornecedor> listarTodos() {
        return fornecedorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Fornecedor> buscarPorId(Long id) {
        return fornecedorRepository.findById(id);
    }

    @Transactional
    public Fornecedor salvar(Fornecedor fornecedor) {
        return fornecedorRepository.save(fornecedor);
    }

    @Transactional
    public void deletar(Long id) {
        fornecedorRepository.deleteById(id);
    }

    public boolean existePorCnpj(String cnpj) {
        return fornecedorRepository.existsByCnpj(cnpj);
    }

    public boolean existePorEmail(String email) {
        return fornecedorRepository.existsByEmail(email);
    }
}