package com.reservas.repository;

import com.reservas.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findBySalaId(Long salaId);

    List<Reserva> findByUsuarioId(Long usuarioId);

    List<Reserva> findByData(LocalDate data);

    @Query("""
            SELECT r FROM Reserva r
            WHERE r.sala.id = :salaId
            AND r.data = :data
            AND (
                (r.horaInicio < :horaFim AND r.horaFim > :horaInicio)
            )
            """)
    List<Reserva> findConflitosHorario(
            @Param("salaId") Long salaId,
            @Param("data") LocalDate data,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFim") LocalTime horaFim);

    @Query("""
            SELECT r FROM Reserva r
            WHERE r.sala.id = :salaId
            AND r.data = :data
            AND r.id != :reservaId
            AND (
                (r.horaInicio < :horaFim AND r.horaFim > :horaInicio)
            )
            """)
    List<Reserva> findConflitosHorarioExcluindoReserva(
            @Param("salaId") Long salaId,
            @Param("data") LocalDate data,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFim") LocalTime horaFim,
            @Param("reservaId") Long reservaId);
}

