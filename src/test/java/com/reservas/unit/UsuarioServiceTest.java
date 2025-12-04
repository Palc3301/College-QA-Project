package com.reservas.unit;

import com.reservas.dto.request.UsuarioRequest;
import com.reservas.dto.response.UsuarioResponse;
import com.reservas.exception.BusinessException;
import com.reservas.exception.ResourceNotFoundException;
import com.reservas.mapper.UsuarioMapper;
import com.reservas.model.Usuario;
import com.reservas.repository.UsuarioRepository;
import com.reservas.service.UsuarioService;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Epic("Reservas de Salas API")
@DisplayName("Testes Unitários - UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @InjectMocks
    private UsuarioService usuarioService;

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
    @DisplayName("Deve criar usuário com sucesso")
    void deveCriarUsuarioComSucesso() {
        UsuarioRequest request = UsuarioRequest.builder()
                .nome("João Silva")
                .email("joao@test.com")
                .build();

        Usuario usuario = Usuario.builder()
                .id(1L)
                .nome("João Silva")
                .email("joao@test.com")
                .build();

        UsuarioResponse response = UsuarioResponse.builder()
                .id(1L)
                .nome("João Silva")
                .email("joao@test.com")
                .build();

        when(usuarioRepository.existsByEmail("joao@test.com")).thenReturn(false);
        when(usuarioMapper.toEntity(request)).thenReturn(usuario);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(usuarioMapper.toResponse(usuario)).thenReturn(response);

        UsuarioResponse resultado = usuarioService.criar(request);

        assertNotNull(resultado);
        assertEquals("João Silva", resultado.getNome());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve listar todos os usuários com sucesso")
    void deveListarTodosUsuariosComSucesso() {
        Usuario usuario1 = Usuario.builder().id(1L).nome("João").email("joao@test.com").build();
        Usuario usuario2 = Usuario.builder().id(2L).nome("Maria").email("maria@test.com").build();

        UsuarioResponse response1 = UsuarioResponse.builder().id(1L).nome("João").email("joao@test.com").build();
        UsuarioResponse response2 = UsuarioResponse.builder().id(2L).nome("Maria").email("maria@test.com").build();

        when(usuarioRepository.findAll()).thenReturn(Arrays.asList(usuario1, usuario2));
        when(usuarioMapper.toResponse(usuario1)).thenReturn(response1);
        when(usuarioMapper.toResponse(usuario2)).thenReturn(response2);

        List<UsuarioResponse> resultado = usuarioService.listarTodos();

        assertEquals(2, resultado.size());
        verify(usuarioRepository).findAll();
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve buscar usuário por ID com sucesso")
    void deveBuscarUsuarioPorIdComSucesso() {
        Usuario usuario = Usuario.builder().id(1L).nome("João").email("joao@test.com").build();
        UsuarioResponse response = UsuarioResponse.builder().id(1L).nome("João").email("joao@test.com").build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioMapper.toResponse(usuario)).thenReturn(response);

        UsuarioResponse resultado = usuarioService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(usuarioRepository).findById(1L);
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve atualizar usuário com sucesso")
    void deveAtualizarUsuarioComSucesso() {
        UsuarioRequest request = UsuarioRequest.builder()
                .nome("João Atualizado")
                .email("joao.novo@test.com")
                .build();

        Usuario usuario = Usuario.builder().id(1L).nome("João").email("joao@test.com").build();
        UsuarioResponse response = UsuarioResponse.builder().id(1L).nome("João Atualizado").email("joao.novo@test.com").build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmailAndIdNot("joao.novo@test.com", 1L)).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(usuarioMapper.toResponse(any(Usuario.class))).thenReturn(response);

        UsuarioResponse resultado = usuarioService.atualizar(1L, request);

        assertNotNull(resultado);
        assertEquals("João Atualizado", resultado.getNome());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @Tag("Positivo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve deletar usuário com sucesso")
    void deveDeletarUsuarioComSucesso() {
        Usuario usuario = Usuario.builder().id(1L).nome("João").email("joao@test.com").build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertDoesNotThrow(() -> usuarioService.deletar(1L));
        verify(usuarioRepository).delete(usuario);
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cenario01: Tentativa de criar usuário com email duplicado")
    void deveLancarExcecaoAoCriarUsuarioComEmailDuplicado() {
        UsuarioRequest request = UsuarioRequest.builder()
                .nome("João")
                .email("existente@test.com")
                .build();

        when(usuarioRepository.existsByEmail("existente@test.com")).thenReturn(true);

        assertThrows(BusinessException.class, () -> usuarioService.criar(request));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de buscar usuário inexistente por ID")
    void deveLancarExcecaoAoBuscarUsuarioInexistente() {
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> usuarioService.buscarPorId(999L));
    }

    @Test
    @Tag("Negativo")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cenario01: Tentativa de atualizar usuário com email duplicado")
    void deveLancarExcecaoAoAtualizarUsuarioComEmailDuplicado() {
        UsuarioRequest request = UsuarioRequest.builder()
                .nome("João")
                .email("existente@test.com")
                .build();

        Usuario usuario = Usuario.builder().id(1L).nome("João").email("joao@test.com").build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmailAndIdNot("existente@test.com", 1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> usuarioService.atualizar(1L, request));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
}

