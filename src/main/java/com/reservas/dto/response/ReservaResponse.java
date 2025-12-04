package com.reservas.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservaResponse {

    private Long id;
    private Long salaId;
    private String salaNome;
    private Long usuarioId;
    private String usuarioNome;
    private String data;
    private String horaInicio;
    private String horaFim;
    private String descricao;
}

