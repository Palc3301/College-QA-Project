package com.reservas.service;

import com.reservas.dto.request.SalaRequest;
import com.reservas.dto.response.SalaResponse;
import com.reservas.exception.BusinessException;
import com.reservas.exception.ResourceNotFoundException;
import com.reservas.mapper.SalaMapper;
import com.reservas.model.Sala;
import com.reservas.repository.SalaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalaService {

    private final SalaRepository salaRepository;
    private final SalaMapper salaMapper;

    @Transactional(readOnly = true)
    public List<SalaResponse> listarTodas() {
        return salaRepository.findAll().stream()
                .map(salaMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalaResponse buscarPorId(Long id) {
        Sala sala = encontrarSalaPorId(id);
        return salaMapper.toResponse(sala);
    }

    @Transactional
    public SalaResponse criar(SalaRequest request) {
        validarNomeUnico(request.getNome(), null);
        Sala sala = salaMapper.toEntity(request);
        sala = salaRepository.save(sala);
        return salaMapper.toResponse(sala);
    }

    @Transactional
    public SalaResponse atualizar(Long id, SalaRequest request) {
        Sala sala = encontrarSalaPorId(id);
        validarNomeUnico(request.getNome(), id);
        salaMapper.updateEntity(sala, request);
        sala = salaRepository.save(sala);
        return salaMapper.toResponse(sala);
    }

    @Transactional
    public void deletar(Long id) {
        Sala sala = encontrarSalaPorId(id);
        salaRepository.delete(sala);
    }

    @Transactional(readOnly = true)
    public List<SalaResponse> buscarDisponiveis(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
        validarHorario(horaInicio, horaFim);
        return salaRepository.findSalasDisponiveis(data, horaInicio, horaFim).stream()
                .map(salaMapper::toResponse)
                .toList();
    }

    private Sala encontrarSalaPorId(Long id) {
        return salaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sala", "id", id));
    }

    private void validarNomeUnico(String nome, Long idExcluir) {
        boolean existe = idExcluir == null
                ? salaRepository.existsByNome(nome)
                : salaRepository.existsByNomeAndIdNot(nome, idExcluir);
        if (existe) {
            throw new BusinessException("Já existe uma sala com este nome", "CONFLICT");
        }
    }

    private void validarHorario(LocalTime horaInicio, LocalTime horaFim) {
        if (horaInicio.isAfter(horaFim) || horaInicio.equals(horaFim)) {
            throw new BusinessException("Hora de início deve ser anterior à hora de fim");
        }
    }
}

