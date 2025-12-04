package com.reservas.mapper;

import com.reservas.dto.request.SalaRequest;
import com.reservas.dto.response.SalaResponse;
import com.reservas.model.Sala;
import org.springframework.stereotype.Component;

@Component
public class SalaMapper {

    public SalaResponse toResponse(Sala sala) {
        return SalaResponse.builder()
                .id(sala.getId())
                .nome(sala.getNome())
                .tipo(sala.getTipo())
                .capacidade(sala.getCapacidade())
                .ativa(sala.getAtiva())
                .build();
    }

    public Sala toEntity(SalaRequest request) {
        return Sala.builder()
                .nome(request.getNome())
                .tipo(request.getTipo())
                .capacidade(request.getCapacidade())
                .ativa(request.getAtiva() != null ? request.getAtiva() : true)
                .build();
    }

    public void updateEntity(Sala sala, SalaRequest request) {
        sala.setNome(request.getNome());
        sala.setTipo(request.getTipo());
        sala.setCapacidade(request.getCapacidade());
        if (request.getAtiva() != null) {
            sala.setAtiva(request.getAtiva());
        }
    }
}

