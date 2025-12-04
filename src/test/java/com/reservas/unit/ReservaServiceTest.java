package com.reservas.unit;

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
import com.reservas.service.ReservaService;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Epic("Reservas de Salas API")
@DisplayName("Testes Unitários - ReservaService")
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private SalaRepository salaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ReservaMapper reservaMapper;

    @InjectMocks
    private ReservaService reservaService;

    private AutoCloseable mocks;

    private Sala sala;
    private Usuario usuario;
    private LocalDate dataFutura;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        sala = Sala.builder().id(1L).nome("Sala Teste").tipo("Reunião").capacidade(10).ativa(true).build();
        usuario = Usuario.builder().id(1L).nome("João").email("joao@test.com").build();
        dataFutura = LocalDate.now().plusDays(1);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve criar reserva com sucesso")
    void deveCriarReservaComSucesso() {
        ReservaRequest request = ReservaRequest.builder()
                .salaId(1L)
                .usuarioId(1L)
                .data(dataFutura.toString())
                .horaInicio("09:00")
                .horaFim("10:00")
                .descricao("Reunião de equipe")
                .build();

        Reserva reserva = Reserva.builder()
                .id(1L)
                .sala(sala)
                .usuario(usuario)
                .data(dataFutura)
                .horaInicio(LocalTime.of(9, 0))
                .horaFim(LocalTime.of(10, 0))
                .descricao("Reunião de equipe")
                .build();

        ReservaResponse response = ReservaResponse.builder()
                .id(1L)
                .salaId(1L)
                .salaNome("Sala Teste")
                .usuarioId(1L)
                .usuarioNome("João")
                .data(dataFutura.toString())
                .horaInicio("09:00")
                .horaFim("10:00")
                .descricao("Reunião de equipe")
                .build();

        when(salaRepository.findById(1L)).thenReturn(Optional.of(sala));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(reservaRepository.findConflitosHorario(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(reservaMapper.toEntity(request, sala, usuario)).thenReturn(reserva);
        when(reservaRepository.save(any(Reserva.class))).thenReturn(reserva);
        when(reservaMapper.toResponse(reserva)).thenReturn(response);

        ReservaResponse resultado = reservaService.criar(request);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getSalaId());
        verify(reservaRepository).save(any(Reserva.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve listar todas as reservas com sucesso")
    void deveListarTodasReservasComSucesso() {
        Reserva reserva1 = Reserva.builder().id(1L).sala(sala).usuario(usuario).data(dataFutura)
                .horaInicio(LocalTime.of(9, 0)).horaFim(LocalTime.of(10, 0)).build();
        Reserva reserva2 = Reserva.builder().id(2L).sala(sala).usuario(usuario).data(dataFutura)
                .horaInicio(LocalTime.of(11, 0)).horaFim(LocalTime.of(12, 0)).build();

        ReservaResponse response1 = ReservaResponse.builder().id(1L).build();
        ReservaResponse response2 = ReservaResponse.builder().id(2L).build();

        when(reservaRepository.findAll()).thenReturn(Arrays.asList(reserva1, reserva2));
        when(reservaMapper.toResponse(reserva1)).thenReturn(response1);
        when(reservaMapper.toResponse(reserva2)).thenReturn(response2);

        List<ReservaResponse> resultado = reservaService.listarTodas();

        assertEquals(2, resultado.size());
        verify(reservaRepository).findAll();
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar reserva por ID com sucesso")
    void deveBuscarReservaPorIdComSucesso() {
        Reserva reserva = Reserva.builder().id(1L).sala(sala).usuario(usuario).data(dataFutura)
                .horaInicio(LocalTime.of(9, 0)).horaFim(LocalTime.of(10, 0)).build();
        ReservaResponse response = ReservaResponse.builder().id(1L).build();

        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reserva));
        when(reservaMapper.toResponse(reserva)).thenReturn(response);

        ReservaResponse resultado = reservaService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(reservaRepository).findById(1L);
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar reservas por sala com sucesso")
    void deveBuscarReservasPorSalaComSucesso() {
        Reserva reserva = Reserva.builder().id(1L).sala(sala).usuario(usuario).data(dataFutura)
                .horaInicio(LocalTime.of(9, 0)).horaFim(LocalTime.of(10, 0)).build();
        ReservaResponse response = ReservaResponse.builder().id(1L).salaId(1L).build();

        when(reservaRepository.findBySalaId(1L)).thenReturn(List.of(reserva));
        when(reservaMapper.toResponse(reserva)).thenReturn(response);

        List<ReservaResponse> resultado = reservaService.buscarPorSala(1L);

        assertFalse(resultado.isEmpty());
        verify(reservaRepository).findBySalaId(1L);
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar reservas por usuário com sucesso")
    void deveBuscarReservasPorUsuarioComSucesso() {
        Reserva reserva = Reserva.builder().id(1L).sala(sala).usuario(usuario).data(dataFutura)
                .horaInicio(LocalTime.of(9, 0)).horaFim(LocalTime.of(10, 0)).build();
        ReservaResponse response = ReservaResponse.builder().id(1L).usuarioId(1L).build();

        when(reservaRepository.findByUsuarioId(1L)).thenReturn(List.of(reserva));
        when(reservaMapper.toResponse(reserva)).thenReturn(response);

        List<ReservaResponse> resultado = reservaService.buscarPorUsuario(1L);

        assertFalse(resultado.isEmpty());
        verify(reservaRepository).findByUsuarioId(1L);
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar reservas por data com sucesso")
    void deveBuscarReservasPorDataComSucesso() {
        Reserva reserva = Reserva.builder().id(1L).sala(sala).usuario(usuario).data(dataFutura)
                .horaInicio(LocalTime.of(9, 0)).horaFim(LocalTime.of(10, 0)).build();
        ReservaResponse response = ReservaResponse.builder().id(1L).data(dataFutura.toString()).build();

        when(reservaRepository.findByData(dataFutura)).thenReturn(List.of(reserva));
        when(reservaMapper.toResponse(reserva)).thenReturn(response);

        List<ReservaResponse> resultado = reservaService.buscarPorData(dataFutura);

        assertFalse(resultado.isEmpty());
        verify(reservaRepository).findByData(dataFutura);
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve deletar reserva com sucesso")
    void deveDeletarReservaComSucesso() {
        Reserva reserva = Reserva.builder().id(1L).sala(sala).usuario(usuario).data(dataFutura)
                .horaInicio(LocalTime.of(9, 0)).horaFim(LocalTime.of(10, 0)).build();

        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reserva));

        assertDoesNotThrow(() -> reservaService.deletar(1L));
        verify(reservaRepository).delete(reserva);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cenario01: Tentativa de criar reserva em sala inativa")
    void deveLancarExcecaoAoCriarReservaEmSalaInativa() {
        Sala salaInativa = Sala.builder().id(2L).nome("Sala Inativa").tipo("Reunião").capacidade(10).ativa(false).build();

        ReservaRequest request = ReservaRequest.builder()
                .salaId(2L)
                .usuarioId(1L)
                .data(dataFutura.toString())
                .horaInicio("09:00")
                .horaFim("10:00")
                .build();

        when(salaRepository.findById(2L)).thenReturn(Optional.of(salaInativa));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertThrows(BusinessException.class, () -> reservaService.criar(request));
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cenario01: Tentativa de criar reserva com conflito de horário")
    void deveLancarExcecaoAoCriarReservaComConflitoHorario() {
        ReservaRequest request = ReservaRequest.builder()
                .salaId(1L)
                .usuarioId(1L)
                .data(dataFutura.toString())
                .horaInicio("09:00")
                .horaFim("10:00")
                .build();

        Reserva reservaExistente = Reserva.builder().id(1L).sala(sala).usuario(usuario).data(dataFutura)
                .horaInicio(LocalTime.of(9, 0)).horaFim(LocalTime.of(10, 0)).build();

        when(salaRepository.findById(1L)).thenReturn(Optional.of(sala));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(reservaRepository.findConflitosHorario(any(), any(), any(), any())).thenReturn(List.of(reservaExistente));

        assertThrows(BusinessException.class, () -> reservaService.criar(request));
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar reserva com horário inválido")
    void deveLancarExcecaoAoCriarReservaComHorarioInvalido() {
        ReservaRequest request = ReservaRequest.builder()
                .salaId(1L)
                .usuarioId(1L)
                .data(dataFutura.toString())
                .horaInicio("10:00")
                .horaFim("09:00")
                .build();

        when(salaRepository.findById(1L)).thenReturn(Optional.of(sala));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertThrows(BusinessException.class, () -> reservaService.criar(request));
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar reserva com sala inexistente")
    void deveLancarExcecaoAoCriarReservaComSalaInexistente() {
        ReservaRequest request = ReservaRequest.builder()
                .salaId(999L)
                .usuarioId(1L)
                .data(dataFutura.toString())
                .horaInicio("09:00")
                .horaFim("10:00")
                .build();

        when(salaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservaService.criar(request));
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de criar reserva com usuário inexistente")
    void deveLancarExcecaoAoCriarReservaComUsuarioInexistente() {
        ReservaRequest request = ReservaRequest.builder()
                .salaId(1L)
                .usuarioId(999L)
                .data(dataFutura.toString())
                .horaInicio("09:00")
                .horaFim("10:00")
                .build();

        when(salaRepository.findById(1L)).thenReturn(Optional.of(sala));
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservaService.criar(request));
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de buscar reserva inexistente")
    void deveLancarExcecaoAoBuscarReservaInexistente() {
        when(reservaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservaService.buscarPorId(999L));
    }
}

