package com.reservas.mapper;

import com.reservas.dto.request.ReservaRequest;
import com.reservas.dto.response.ReservaResponse;
import com.reservas.model.Reserva;
import com.reservas.model.Sala;
import com.reservas.model.Usuario;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class ReservaMapper {

    public ReservaResponse toResponse(Reserva reserva) {
        return ReservaResponse.builder()
                .id(reserva.getId())
                .salaId(reserva.getSala().getId())
                .salaNome(reserva.getSala().getNome())
                .usuarioId(reserva.getUsuario().getId())
                .usuarioNome(reserva.getUsuario().getNome())
                .data(reserva.getData().toString())
                .horaInicio(reserva.getHoraInicio().toString())
                .horaFim(reserva.getHoraFim().toString())
                .descricao(reserva.getDescricao())
                .build();
    }

    public Reserva toEntity(ReservaRequest request, Sala sala, Usuario usuario) {
        return Reserva.builder()
                .sala(sala)
                .usuario(usuario)
                .data(LocalDate.parse(request.getData()))
                .horaInicio(LocalTime.parse(request.getHoraInicio()))
                .horaFim(LocalTime.parse(request.getHoraFim()))
                .descricao(request.getDescricao())
                .build();
    }

    public void updateEntity(Reserva reserva, ReservaRequest request, Sala sala, Usuario usuario) {
        reserva.setSala(sala);
        reserva.setUsuario(usuario);
        reserva.setData(LocalDate.parse(request.getData()));
        reserva.setHoraInicio(LocalTime.parse(request.getHoraInicio()));
        reserva.setHoraFim(LocalTime.parse(request.getHoraFim()));
        reserva.setDescricao(request.getDescricao());
    }
}

