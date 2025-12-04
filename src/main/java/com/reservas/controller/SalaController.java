package com.reservas.controller;

import com.reservas.dto.request.SalaRequest;
import com.reservas.dto.response.SalaResponse;
import com.reservas.service.SalaService;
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
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/salas")
@RequiredArgsConstructor
@Tag(name = "Salas", description = "Gerenciamento de salas de reunião")
public class SalaController {

    private final SalaService salaService;

    @GetMapping
    @Operation(summary = "Listar todas as salas", description = "Retorna uma lista com todas as salas cadastradas")
    @ApiResponse(responseCode = "200", description = "Lista de salas retornada com sucesso")
    public ResponseEntity<List<SalaResponse>> listarTodas() {
        return ResponseEntity.ok(salaService.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar sala por ID", description = "Retorna uma sala específica pelo seu ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sala encontrada"),
            @ApiResponse(responseCode = "404", description = "Sala não encontrada")
    })
    public ResponseEntity<SalaResponse> buscarPorId(
            @Parameter(description = "ID da sala") @PathVariable Long id) {
        return ResponseEntity.ok(salaService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar nova sala", description = "Cria uma nova sala de reunião")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Sala criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Sala com este nome já existe")
    })
    public ResponseEntity<SalaResponse> criar(@Valid @RequestBody SalaRequest request) {
        SalaResponse response = salaService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar sala", description = "Atualiza os dados de uma sala existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sala atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Sala não encontrada"),
            @ApiResponse(responseCode = "409", description = "Sala com este nome já existe")
    })
    public ResponseEntity<SalaResponse> atualizar(
            @Parameter(description = "ID da sala") @PathVariable Long id,
            @Valid @RequestBody SalaRequest request) {
        return ResponseEntity.ok(salaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar sala", description = "Remove uma sala do sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sala removida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Sala não encontrada")
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID da sala") @PathVariable Long id) {
        salaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/disponiveis")
    @Operation(summary = "Buscar salas disponíveis", description = "Retorna salas disponíveis para um determinado período")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de salas disponíveis"),
            @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    })
    public ResponseEntity<List<SalaResponse>> buscarDisponiveis(
            @Parameter(description = "Data da reserva (YYYY-MM-DD)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @Parameter(description = "Hora de início (HH:mm)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @Parameter(description = "Hora de fim (HH:mm)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFim) {
        return ResponseEntity.ok(salaService.buscarDisponiveis(data, horaInicio, horaFim));
    }
}

