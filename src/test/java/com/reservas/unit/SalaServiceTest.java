package com.reservas.unit;

import com.reservas.dto.request.SalaRequest;
import com.reservas.dto.response.SalaResponse;
import com.reservas.exception.BusinessException;
import com.reservas.exception.ResourceNotFoundException;
import com.reservas.mapper.SalaMapper;
import com.reservas.model.Sala;
import com.reservas.repository.SalaRepository;
import com.reservas.service.SalaService;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Epic("Reservas de Salas API")
@DisplayName("Testes Unitários - SalaService")
class SalaServiceTest {

    @Mock
    private SalaRepository salaRepository;

    @Mock
    private SalaMapper salaMapper;

    @InjectMocks
    private SalaService salaService;

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve criar sala com sucesso")
    void deveCriarSalaComSucesso() {
        SalaRequest request = SalaRequest.builder()
                .nome("Sala Teste")
                .tipo("Reunião")
                .capacidade(10)
                .ativa(true)
                .build();

        Sala sala = Sala.builder()
                .id(1L)
                .nome("Sala Teste")
                .tipo("Reunião")
                .capacidade(10)
                .ativa(true)
                .build();

        SalaResponse response = SalaResponse.builder()
                .id(1L)
                .nome("Sala Teste")
                .tipo("Reunião")
                .capacidade(10)
                .ativa(true)
                .build();

        when(salaRepository.existsByNome("Sala Teste")).thenReturn(false);
        when(salaMapper.toEntity(request)).thenReturn(sala);
        when(salaRepository.save(any(Sala.class))).thenReturn(sala);
        when(salaMapper.toResponse(sala)).thenReturn(response);

        SalaResponse resultado = salaService.criar(request);

        assertNotNull(resultado);
        assertEquals("Sala Teste", resultado.getNome());
        assertEquals("Reunião", resultado.getTipo());
        verify(salaRepository).save(any(Sala.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve listar todas as salas com sucesso")
    void deveListarTodasSalasComSucesso() {
        Sala sala1 = Sala.builder().id(1L).nome("Sala 1").tipo("Reunião").capacidade(10).ativa(true).build();
        Sala sala2 = Sala.builder().id(2L).nome("Sala 2").tipo("Treinamento").capacidade(20).ativa(true).build();

        SalaResponse response1 = SalaResponse.builder().id(1L).nome("Sala 1").tipo("Reunião").capacidade(10).ativa(true).build();
        SalaResponse response2 = SalaResponse.builder().id(2L).nome("Sala 2").tipo("Treinamento").capacidade(20).ativa(true).build();

        when(salaRepository.findAll()).thenReturn(Arrays.asList(sala1, sala2));
        when(salaMapper.toResponse(sala1)).thenReturn(response1);
        when(salaMapper.toResponse(sala2)).thenReturn(response2);

        List<SalaResponse> resultado = salaService.listarTodas();

        assertEquals(2, resultado.size());
        verify(salaRepository).findAll();
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar sala por ID com sucesso")
    void deveBuscarSalaPorIdComSucesso() {
        Sala sala = Sala.builder().id(1L).nome("Sala Teste").tipo("Reunião").capacidade(10).ativa(true).build();
        SalaResponse response = SalaResponse.builder().id(1L).nome("Sala Teste").tipo("Reunião").capacidade(10).ativa(true).build();

        when(salaRepository.findById(1L)).thenReturn(Optional.of(sala));
        when(salaMapper.toResponse(sala)).thenReturn(response);

        SalaResponse resultado = salaService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(salaRepository).findById(1L);
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve atualizar sala com sucesso")
    void deveAtualizarSalaComSucesso() {
        SalaRequest request = SalaRequest.builder()
                .nome("Sala Atualizada")
                .tipo("Conferência")
                .capacidade(15)
                .ativa(true)
                .build();

        Sala sala = Sala.builder().id(1L).nome("Sala Teste").tipo("Reunião").capacidade(10).ativa(true).build();
        SalaResponse response = SalaResponse.builder().id(1L).nome("Sala Atualizada").tipo("Conferência").capacidade(15).ativa(true).build();

        when(salaRepository.findById(1L)).thenReturn(Optional.of(sala));
        when(salaRepository.existsByNomeAndIdNot("Sala Atualizada", 1L)).thenReturn(false);
        when(salaRepository.save(any(Sala.class))).thenReturn(sala);
        when(salaMapper.toResponse(any(Sala.class))).thenReturn(response);

        SalaResponse resultado = salaService.atualizar(1L, request);

        assertNotNull(resultado);
        assertEquals("Sala Atualizada", resultado.getNome());
        verify(salaRepository).save(any(Sala.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve deletar sala com sucesso")
    void deveDeletarSalaComSucesso() {
        Sala sala = Sala.builder().id(1L).nome("Sala Teste").tipo("Reunião").capacidade(10).ativa(true).build();

        when(salaRepository.findById(1L)).thenReturn(Optional.of(sala));

        assertDoesNotThrow(() -> salaService.deletar(1L));
        verify(salaRepository).delete(sala);
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve buscar salas disponíveis com sucesso")
    void deveBuscarSalasDisponiveisComSucesso() {
        LocalDate data = LocalDate.now().plusDays(1);
        LocalTime horaInicio = LocalTime.of(9, 0);
        LocalTime horaFim = LocalTime.of(10, 0);

        Sala sala = Sala.builder().id(1L).nome("Sala Disponível").tipo("Reunião").capacidade(10).ativa(true).build();
        SalaResponse response = SalaResponse.builder().id(1L).nome("Sala Disponível").tipo("Reunião").capacidade(10).ativa(true).build();

        when(salaRepository.findSalasDisponiveis(data, horaInicio, horaFim)).thenReturn(List.of(sala));
        when(salaMapper.toResponse(sala)).thenReturn(response);

        List<SalaResponse> resultado = salaService.buscarDisponiveis(data, horaInicio, horaFim);

        assertFalse(resultado.isEmpty());
        verify(salaRepository).findSalasDisponiveis(data, horaInicio, horaFim);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cenario01: Tentativa de criar sala com nome duplicado")
    void deveLancarExcecaoAoCriarSalaComNomeDuplicado() {
        SalaRequest request = SalaRequest.builder()
                .nome("Sala Existente")
                .tipo("Reunião")
                .capacidade(10)
                .ativa(true)
                .build();

        when(salaRepository.existsByNome("Sala Existente")).thenReturn(true);

        assertThrows(BusinessException.class, () -> salaService.criar(request));
        verify(salaRepository, never()).save(any(Sala.class));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de buscar sala inexistente por ID")
    void deveLancarExcecaoAoBuscarSalaInexistente() {
        when(salaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> salaService.buscarPorId(999L));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de buscar salas disponíveis com horário inválido")
    void deveLancarExcecaoComHorarioInvalido() {
        LocalDate data = LocalDate.now().plusDays(1);
        LocalTime horaInicio = LocalTime.of(10, 0);
        LocalTime horaFim = LocalTime.of(9, 0);

        assertThrows(BusinessException.class, () -> salaService.buscarDisponiveis(data, horaInicio, horaFim));
    }
}

