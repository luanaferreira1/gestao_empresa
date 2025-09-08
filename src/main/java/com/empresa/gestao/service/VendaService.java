package com.empresa.gestao.service;

import com.empresa.gestao.model.Venda;
import com.empresa.gestao.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VendaService {

    @Autowired
    private VendaRepository vendaRepository;

    @Transactional(readOnly = true)
    public List<Venda> listarTodos() {
        return vendaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Venda> buscarPorId(Long id) {
        return vendaRepository.findById(id);
    }

    @Transactional
    public Venda salvar(Venda venda) {
        return vendaRepository.save(venda);
    }

    @Transactional
    public void deletar(Long id) {
        vendaRepository.deleteById(id);
    }
}