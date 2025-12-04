package com.reservas.repository;

import com.reservas.model.Sala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalaRepository extends JpaRepository<Sala, Long> {

    Optional<Sala> findByNome(String nome);

    boolean existsByNome(String nome);

    boolean existsByNomeAndIdNot(String nome, Long id);

    List<Sala> findByAtivaTrue();

    @Query("""
            SELECT s FROM Sala s
            WHERE s.ativa = true
            AND s.id NOT IN (
                SELECT r.sala.id FROM Reserva r
                WHERE r.data = :data
                AND (
                    (r.horaInicio < :horaFim AND r.horaFim > :horaInicio)
                )
            )
            """)
    List<Sala> findSalasDisponiveis(
            @Param("data") LocalDate data,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFim") LocalTime horaFim);
}

