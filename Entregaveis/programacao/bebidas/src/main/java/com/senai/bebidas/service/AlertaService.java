package com.senai.bebidas.service;

import com.senai.bebidas.dto.AlertaDTO;
import com.senai.bebidas.entity.Insumo;
import com.senai.bebidas.repository.InsumoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class AlertaService {

    private final InsumoRepository insumoRepository;

    public AlertaService(InsumoRepository insumoRepository) {
        this.insumoRepository = insumoRepository;
    }

    @Transactional(readOnly = true)
    public List<AlertaDTO> estoqueCritico() {
        // RN-12: considerar somente insumos ativos
        List<Insumo> lista = insumoRepository.findByAtivoTrue(Sort.by("nome").ascending());
        List<AlertaDTO> alertas = new ArrayList<>();
        for (Insumo i : lista) {
            if (i.getQuantidadeAtual().compareTo(i.getEstoqueMinimo()) <= 0) {
                alertas.add(new AlertaDTO(
                        i.getId(),
                        i.getNome(),
                        i.getQuantidadeAtual(),
                        i.getEstoqueMinimo(),
                        "CRITICO"));
            }
        }
        return alertas;
    }
}
