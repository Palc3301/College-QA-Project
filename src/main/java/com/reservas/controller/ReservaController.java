package com.reservas.controller;

import com.reservas.dto.request.ReservaRequest;
import com.reservas.dto.response.ReservaResponse;
import com.reservas.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservas")
@RequiredArgsConstructor
@Tag(name = "Reservas", description = "Gerenciamento de reservas de salas")
public class ReservaController {

    private final ReservaService reservaService;

    @GetMapping
    @Operation(summary = "Listar todas as reservas", description = "Retorna uma lista com todas as reservas")
    @ApiResponse(responseCode = "200", description = "Lista de reservas retornada com sucesso")
    public ResponseEntity<List<ReservaResponse>> listarTodas() {
        return ResponseEntity.ok(reservaService.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar reserva por ID", description = "Retorna uma reserva específica pelo seu ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reserva encontrada"),
            @ApiResponse(responseCode = "404", description = "Reserva não encontrada")
    })
    public ResponseEntity<ReservaResponse> buscarPorId(
            @Parameter(description = "ID da reserva") @PathVariable Long id) {
        return ResponseEntity.ok(reservaService.buscarPorId(id));
    }

    @GetMapping("/sala/{salaId}")
    @Operation(summary = "Buscar reservas por sala", description = "Retorna todas as reservas de uma sala específica")
    @ApiResponse(responseCode = "200", description = "Lista de reservas da sala")
    public ResponseEntity<List<ReservaResponse>> buscarPorSala(
            @Parameter(description = "ID da sala") @PathVariable Long salaId) {
        return ResponseEntity.ok(reservaService.buscarPorSala(salaId));
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Buscar reservas por usuário", description = "Retorna todas as reservas de um usuário específico")
    @ApiResponse(responseCode = "200", description = "Lista de reservas do usuário")
    public ResponseEntity<List<ReservaResponse>> buscarPorUsuario(
            @Parameter(description = "ID do usuário") @PathVariable Long usuarioId) {
        return ResponseEntity.ok(reservaService.buscarPorUsuario(usuarioId));
    }

    @GetMapping("/data/{data}")
    @Operation(summary = "Buscar reservas por data", description = "Retorna todas as reservas de uma data específica")
    @ApiResponse(responseCode = "200", description = "Lista de reservas da data")
    public ResponseEntity<List<ReservaResponse>> buscarPorData(
            @Parameter(description = "Data das reservas (YYYY-MM-DD)")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(reservaService.buscarPorData(data));
    }

    @PostMapping
    @Operation(summary = "Criar nova reserva", description = "Cria uma nova reserva de sala")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Reserva criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou sala inativa"),
            @ApiResponse(responseCode = "404", description = "Sala ou usuário não encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflito de horário com outra reserva")
    })
    public ResponseEntity<ReservaResponse> criar(@Valid @RequestBody ReservaRequest request) {
        ReservaResponse response = reservaService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar reserva", description = "Atualiza os dados de uma reserva existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reserva atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou sala inativa"),
            @ApiResponse(responseCode = "404", description = "Reserva, sala ou usuário não encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflito de horário com outra reserva")
    })
    public ResponseEntity<ReservaResponse> atualizar(
            @Parameter(description = "ID da reserva") @PathVariable Long id,
            @Valid @RequestBody ReservaRequest request) {
        return ResponseEntity.ok(reservaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar reserva", description = "Remove uma reserva do sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Reserva removida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Reserva não encontrada")
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID da reserva") @PathVariable Long id) {
        reservaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}

