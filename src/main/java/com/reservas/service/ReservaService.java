package com.reservas.service;

import com.reservas.dto.request.ReservaRequest;
import com.reservas.dto.response.ReservaResponse;
import com.reservas.exception.BusinessException;
import com.reservas.exception.ResourceNotFoundException;
import com.reservas.mapper.ReservaMapper;
import com.reservas.model.Reserva;
import com.reservas.model.Sala;
import com.reservas.model.Usuario;
import com.reservas.repository.ReservaRepository;
import com.reservas.repository.SalaRepository;
import com.reservas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final SalaRepository salaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ReservaMapper reservaMapper;

    @Transactional(readOnly = true)
    public List<ReservaResponse> listarTodas() {
        return reservaRepository.findAll().stream()
                .map(reservaMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponse buscarPorId(Long id) {
        Reserva reserva = encontrarReservaPorId(id);
        return reservaMapper.toResponse(reserva);
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> buscarPorSala(Long salaId) {
        return reservaRepository.findBySalaId(salaId).stream()
                .map(reservaMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> buscarPorUsuario(Long usuarioId) {
        return reservaRepository.findByUsuarioId(usuarioId).stream()
                .map(reservaMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> buscarPorData(LocalDate data) {
        return reservaRepository.findByData(data).stream()
                .map(reservaMapper::toResponse)
                .toList();
    }

    @Transactional
    public ReservaResponse criar(ReservaRequest request) {
        Sala sala = encontrarSala(request.getSalaId());
        Usuario usuario = encontrarUsuario(request.getUsuarioId());

        LocalDate data = LocalDate.parse(request.getData());
        LocalTime horaInicio = LocalTime.parse(request.getHoraInicio());
        LocalTime horaFim = LocalTime.parse(request.getHoraFim());

        validarSalaAtiva(sala);
        validarHorario(horaInicio, horaFim);
        validarConflitoHorario(sala.getId(), data, horaInicio, horaFim, null);

        Reserva reserva = reservaMapper.toEntity(request, sala, usuario);
        reserva = reservaRepository.save(reserva);
        return reservaMapper.toResponse(reserva);
    }

    @Transactional
    public ReservaResponse atualizar(Long id, ReservaRequest request) {
        Reserva reserva = encontrarReservaPorId(id);
        Sala sala = encontrarSala(request.getSalaId());
        Usuario usuario = encontrarUsuario(request.getUsuarioId());

        LocalDate data = LocalDate.parse(request.getData());
        LocalTime horaInicio = LocalTime.parse(request.getHoraInicio());
        LocalTime horaFim = LocalTime.parse(request.getHoraFim());

        validarSalaAtiva(sala);
        validarHorario(horaInicio, horaFim);
        validarConflitoHorario(sala.getId(), data, horaInicio, horaFim, id);

        reservaMapper.updateEntity(reserva, request, sala, usuario);
        reserva = reservaRepository.save(reserva);
        return reservaMapper.toResponse(reserva);
    }

    @Transactional
    public void deletar(Long id) {
        Reserva reserva = encontrarReservaPorId(id);
        reservaRepository.delete(reserva);
    }

    private Reserva encontrarReservaPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
    }

    private Sala encontrarSala(Long salaId) {
        return salaRepository.findById(salaId)
                .orElseThrow(() -> new ResourceNotFoundException("Sala", "id", salaId));
    }

    private Usuario encontrarUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", usuarioId));
    }

    private void validarSalaAtiva(Sala sala) {
        if (!sala.getAtiva()) {
            throw new BusinessException("Não é possível reservar uma sala inativa");
        }
    }

    private void validarHorario(LocalTime horaInicio, LocalTime horaFim) {
        if (horaInicio.isAfter(horaFim) || horaInicio.equals(horaFim)) {
            throw new BusinessException("Hora de início deve ser anterior à hora de fim");
        }
    }

    private void validarConflitoHorario(Long salaId, LocalDate data, LocalTime horaInicio,
                                        LocalTime horaFim, Long reservaIdExcluir) {
        List<Reserva> conflitos = reservaIdExcluir == null
                ? reservaRepository.findConflitosHorario(salaId, data, horaInicio, horaFim)
                : reservaRepository.findConflitosHorarioExcluindoReserva(salaId, data, horaInicio, horaFim, reservaIdExcluir);

        if (!conflitos.isEmpty()) {
            throw new BusinessException("Já existe uma reserva para esta sala no horário solicitado", "CONFLICT");
        }
    }
}

