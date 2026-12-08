package com.senai.bebidas.service;

import com.senai.bebidas.dto.UsuarioDTO;
import com.senai.bebidas.dto.UsuarioRequest;
import com.senai.bebidas.dto.UsuarioUpdateRequest;
import com.senai.bebidas.entity.Usuario;
import com.senai.bebidas.exception.EntityNotFoundException;
import com.senai.bebidas.exception.NotFoundIdException;
import com.senai.bebidas.exception.BusinessException;
import com.senai.bebidas.exception.ValidationException;
import com.senai.bebidas.exception.AlreadyExistsException;
import com.senai.bebidas.repository.UsuarioRepository;
import com.senai.bebidas.util.FiltroAtivo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioDTO cadastrar(UsuarioRequest request) {
        if (usuarioRepository.existsByLogin(request.getLogin())) {
            throw new AlreadyExistsException("Login já cadastrado");
        }
        Usuario usuario = new Usuario(
                request.getNome(),
                request.getLogin(),
                passwordEncoder.encode(request.getSenha())
        );
        usuario = usuarioRepository.save(usuario);
        return toDTO(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundIdException("Usuário não encontrado"));
        return toDTO(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorLogin(String login) {
        return usuarioRepository.findByLogin(login)
                .map(this::toDTO)
                .orElseThrow(() -> new NotFoundIdException("Usuário não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listar(String ativo) {
        FiltroAtivo.interpretar(ativo); // valida
        Boolean filtro = FiltroAtivo.interpretar(ativo);
        List<Usuario> usuarios;
        if (filtro == null) {
            usuarios = usuarioRepository.findAll();
        } else if (filtro) {
            usuarios = usuarioRepository.findByAtivoTrue();
        } else {
            usuarios = usuarioRepository.findByAtivoFalse();
        }
        return usuarios.stream().map(this::toDTO).toList();
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, UsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundIdException("Usuário não encontrado"));
        if (!usuario.getLogin().equals(request.getLogin()) && usuarioRepository.existsByLogin(request.getLogin())) {
            throw new AlreadyExistsException("Login já cadastrado");
        }
        if (request.getAtivo() == null) {
            throw new ValidationException("O campo ativo é obrigatório");
        }
        usuario.setNome(request.getNome());
        usuario.setLogin(request.getLogin());
        usuario.setAtivo(request.getAtivo());
        usuario = usuarioRepository.save(usuario);
        return toDTO(usuario);
    }

    @Transactional
    public void inativar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundIdException("Usuário não encontrado"));
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundIdException("Usuário não encontrado"));
        if (!usuario.getLogin().equals(request.getLogin()) && usuarioRepository.existsByLogin(request.getLogin())) {
            throw new AlreadyExistsException("Login já cadastrado");
        }
        usuario.setNome(request.getNome());
        usuario.setLogin(request.getLogin());
        usuario.setAtivo(request.getAtivo());
        usuario = usuarioRepository.save(usuario);
        return toDTO(usuario);
    }

    private UsuarioDTO toDTO(Usuario u) {
        return new UsuarioDTO(u.getId(), u.getNome(), u.getLogin(), u.isAtivo());
    }
}
