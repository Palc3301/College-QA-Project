package com.reservas.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservaRequest {

    @NotNull(message = "ID da sala é obrigatório")
    private Long salaId;

    @NotNull(message = "ID do usuário é obrigatório")
    private Long usuarioId;

    @NotBlank(message = "Data é obrigatória")
    private String data;

    @NotBlank(message = "Hora de início é obrigatória")
    private String horaInicio;

    @NotBlank(message = "Hora de fim é obrigatória")
    private String horaFim;

    private String descricao;
}

