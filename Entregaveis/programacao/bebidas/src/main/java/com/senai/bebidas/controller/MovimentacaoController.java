package com.senai.bebidas.controller;

import com.senai.bebidas.dto.MovimentacaoDTO;
import com.senai.bebidas.dto.MovimentacaoRequest;
import com.senai.bebidas.exception.AuthenticationException;
import com.senai.bebidas.exception.ValidationException;
import com.senai.bebidas.security.JwtUtil;
import com.senai.bebidas.service.MovimentacaoService;
import com.senai.bebidas.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;
    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;

    public MovimentacaoController(MovimentacaoService movimentacaoService, UsuarioService usuarioService, JwtUtil jwtUtil) {
        this.movimentacaoService = movimentacaoService;
        this.usuarioService = usuarioService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoDTO> registrar(@Valid @RequestBody MovimentacaoRequest request,
                                                     @RequestHeader("Authorization") String authorization) {
        String token = extrairToken(authorization);
        String login = jwtUtil.extractUsername(token);
        Long usuarioId = usuarioService.buscarPorLogin(login).getId();

        MovimentacaoDTO dto = movimentacaoService.registrar(request, usuarioId);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<MovimentacaoDTO>> listar(
            @RequestParam(required = false) Long insumoId,
            @RequestParam(required = false) Long setorId,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) LocalDate dataInicio,
            @RequestParam(required = false) LocalDate dataFim) {
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new ValidationException("dataInicio nao pode ser posterior a dataFim");
        }
        List<MovimentacaoDTO> lista = movimentacaoService.listar(
                insumoId, setorId, usuarioId, tipo, dataInicio, dataFim);
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoDTO> buscarPorId(@PathVariable Long id) {
        MovimentacaoDTO dto = movimentacaoService.buscarPorId(id);
        return ResponseEntity.ok(dto);
    }

    private String extrairToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new AuthenticationException("Autenticação necessária");
        }
        return authorization.substring("Bearer ".length());
    }
}
