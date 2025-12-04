package com.reservas.service;

import com.reservas.dto.request.UsuarioRequest;
import com.reservas.dto.response.UsuarioResponse;
import com.reservas.exception.BusinessException;
import com.reservas.exception.ResourceNotFoundException;
import com.reservas.mapper.UsuarioMapper;
import com.reservas.model.Usuario;
import com.reservas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(usuarioMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = encontrarUsuarioPorId(id);
        return usuarioMapper.toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        validarEmailUnico(request.getEmail(), null);
        Usuario usuario = usuarioMapper.toEntity(request);
        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest request) {
        Usuario usuario = encontrarUsuarioPorId(id);
        validarEmailUnico(request.getEmail(), id);
        usuarioMapper.updateEntity(usuario, request);
        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.toResponse(usuario);
    }

    @Transactional
    public void deletar(Long id) {
        Usuario usuario = encontrarUsuarioPorId(id);
        usuarioRepository.delete(usuario);
    }

    private Usuario encontrarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
    }

    private void validarEmailUnico(String email, Long idExcluir) {
        boolean existe = idExcluir == null
                ? usuarioRepository.existsByEmail(email)
                : usuarioRepository.existsByEmailAndIdNot(email, idExcluir);
        if (existe) {
            throw new BusinessException("Já existe um usuário com este email", "CONFLICT");
        }
    }
}

