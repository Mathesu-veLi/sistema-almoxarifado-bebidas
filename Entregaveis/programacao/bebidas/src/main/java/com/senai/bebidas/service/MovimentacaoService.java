package com.senai.bebidas.service;

import com.senai.bebidas.dto.MovimentacaoDTO;
import com.senai.bebidas.dto.MovimentacaoRequest;
import com.senai.bebidas.entity.Insumo;
import com.senai.bebidas.entity.Movimentacao;
import com.senai.bebidas.entity.Setor;
import com.senai.bebidas.entity.Usuario;
import com.senai.bebidas.exception.EntityNotFoundException;
import com.senai.bebidas.exception.NotFoundIdException;
import com.senai.bebidas.exception.BusinessException;
import com.senai.bebidas.exception.ValidationException;
import com.senai.bebidas.exception.EstoqueInsuficienteException;
import com.senai.bebidas.exception.EntidadeInativaException;
import com.senai.bebidas.repository.InsumoRepository;
import com.senai.bebidas.repository.MovimentacaoRepository;
import com.senai.bebidas.repository.SetorRepository;
import com.senai.bebidas.repository.UsuarioRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class MovimentacaoService {

    private final InsumoRepository insumoRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final SetorRepository setorRepository;
    private final UsuarioRepository usuarioRepository;

    public MovimentacaoService(InsumoRepository insumoRepository, MovimentacaoRepository movimentacaoRepository, SetorRepository setorRepository, UsuarioRepository usuarioRepository) {
        this.insumoRepository = insumoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.setorRepository = setorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public MovimentacaoDTO registrar(MovimentacaoRequest request, Long usuarioIdAutenticado) {
        Movimentacao.Tipo tipo = parseTipo(request.getTipo());

        Insumo insumo = buscarInsumoAtivo(request.getInsumoId());
        Setor setor = buscarSetorSeNecessario(tipo, request.getSetorId());
        Usuario usuario = buscarUsuario(usuarioIdAutenticado);

        validarRegistro(request, insumo, setor);

        BigDecimal saldoAnterior = insumo.getQuantidadeAtual();
        BigDecimal saldoAtual = insumo.movimentarEstoque(tipo, request.getQuantidade());
        insumoRepository.save(insumo);

        Movimentacao mov = criarMovimentacao(request, tipo, insumo, setor, usuario, saldoAnterior, saldoAtual);
        return toDTO(movimentacaoRepository.save(mov));
    }

    private Insumo buscarInsumoAtivo(Long insumoId) {
        Insumo insumo = insumoRepository.findByIdForUpdate(insumoId);
        if (insumo == null) {
            throw new NotFoundIdException("Insumo não encontrado");
        }
        if (!insumo.isAtivo()) {
            throw new EntidadeInativaException("Insumo inativo não pode ser movimentado");
        }
        return insumo;
    }

    private Setor buscarSetorSeNecessario(Movimentacao.Tipo tipo, Long setorId) {
        if (tipo != Movimentacao.Tipo.SAIDA || setorId == null) {
            return null;
        }
        return setorRepository.findById(setorId)
                .orElseThrow(() -> new NotFoundIdException("Setor não encontrado"));
    }

    private Usuario buscarUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NotFoundIdException("Usuário autenticado não encontrado"));
    }

    private Movimentacao criarMovimentacao(
            MovimentacaoRequest request,
            Movimentacao.Tipo tipo,
            Insumo insumo,
            Setor setor,
            Usuario usuario,
            BigDecimal saldoAnterior,
            BigDecimal saldoAtual) {
        return new Movimentacao(
                insumo,
                tipo,
                request.getQuantidade(),
                setor,
                usuario,
                request.getDataMovimentacao(),
                OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")),
                request.getLote(),
                request.getValidade(),
                saldoAnterior,
                saldoAtual
        );
    }

    private void validarRegistro(MovimentacaoRequest request, Insumo insumo, Setor setor) {
        Movimentacao.Tipo tipo = parseTipo(request.getTipo());

        validarData(request.getDataMovimentacao(), request.getValidade());
        validarQuantidade(request.getQuantidade(), insumo);

        if (tipo == Movimentacao.Tipo.SAIDA) {
            validarSaida(request, setor);
        }
    }

    private Movimentacao.Tipo parseTipo(String tipo) {
        try {
            return Movimentacao.Tipo.valueOf(tipo);
        } catch (Exception e) {
            throw new BusinessException("Tipo deve ser ENTRADA ou SAIDA");
        }
    }

    private void validarData(LocalDate dataMov, LocalDate validade) {
        if (dataMov != null && dataMov.isAfter(LocalDate.now())) {
            throw new ValidationException("Data operacional não pode ser futura (RN-13)");
        }
        if (validade != null && dataMov != null && validade.isBefore(dataMov)) {
            throw new BusinessException("Validade não pode ser anterior à data da movimentação");
        }
    }

    private void validarQuantidade(BigDecimal quantidade, Insumo insumo) {
        if (quantidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Quantidade deve ser estritamente positiva (RN-02)");
        }

        boolean isUnidadeInteira = insumo.getUnidadeMedida() == Insumo.UnidadeMedida.UN;
        boolean temCasaDecimal = quantidade.stripTrailingZeros().scale() > 0;

        if (isUnidadeInteira && temCasaDecimal) {
            throw new BusinessException("Insumo UN não aceita quantidade fracionária (RN-02)");
        }
    }

    private void validarSaida(MovimentacaoRequest request, Setor setor) {
        if (setor == null) {
            throw new BusinessException("SAIDA exige setor (RN-06)");
        }
        if (!setor.isAtivo()) {
            throw new EntidadeInativaException("Setor inativo não permitido para SAIDA (RN-06)");
        }
        if (request.getLote() != null || request.getValidade() != null) {
            throw new BusinessException("SAIDA não recebe lote/validade (RN-06)");
        }
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoDTO> listar(Long insumoId, Long setorId, Long usuarioId, String tipo,
                                        LocalDate dataInicio, LocalDate dataFim) {
        Specification<Movimentacao> spec = (root, query, cb) -> cb.conjunction();

        if (insumoId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("insumo").get("id"), insumoId));
        }
        if (setorId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("setor").get("id"), setorId));
        }
        if (usuarioId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("usuario").get("id"), usuarioId));
        }
        if (tipo != null && !tipo.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("tipo"), Movimentacao.Tipo.valueOf(tipo)));
        }
        if (dataInicio != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dataMovimentacao"), dataInicio));
        }
        if (dataFim != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("dataMovimentacao"), dataFim));
        }

        // Ordenação: dataRegistro decrescente, id decrescente (contrato)
        List<Movimentacao> lista = movimentacaoRepository.findAll(spec,
                org.springframework.data.domain.Sort.by(
                        org.springframework.data.domain.Sort.Order.desc("dataRegistro"),
                        org.springframework.data.domain.Sort.Order.desc("id")
                ));
        return lista.stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public MovimentacaoDTO buscarPorId(Long id) {
        Movimentacao mov = movimentacaoRepository.findById(id)
                .orElseThrow(() -> new NotFoundIdException("Movimentação não encontrada"));
        return toDTO(mov);
    }

    private MovimentacaoDTO toDTO(Movimentacao m) {
        return new MovimentacaoDTO(
                m.getId(),
                m.getInsumo().getId(),
                m.getTipo().name(),
                m.getQuantidade(),
                m.getSetor() != null ? m.getSetor().getId() : null,
                m.getUsuario().getId(),
                m.getDataMovimentacao(),
                m.getDataRegistro(),
                m.getLote(),
                m.getValidade(),
                m.getSaldoAnterior(),
                m.getSaldoAtual()
        );
    }
}
