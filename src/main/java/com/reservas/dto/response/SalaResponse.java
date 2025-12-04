package com.reservas.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalaResponse {

    private Long id;
    private String nome;
    private String tipo;
    private Integer capacidade;
    private Boolean ativa;
}

