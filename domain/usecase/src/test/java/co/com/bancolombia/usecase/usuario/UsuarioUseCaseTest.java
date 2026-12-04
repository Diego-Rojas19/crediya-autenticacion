package co.com.bancolombia.usecase.usuario;

import co.com.bancolombia.model.exception.BusinessException;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioUseCaseTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private UsuarioUseCase usuarioUseCase;

    @BeforeEach
    void setUp() {
        usuarioUseCase = new UsuarioUseCase(usuarioRepository);
    }

    @Test
    void deberiaRegistrarUsuarioValidoConRolPorDefecto() {
        Usuario usuario = Usuario.builder()
                .nombres("Diego")
                .apellidos("Rojas")
                .correoElectronico("diego.rojas@ejemplo.com")
                .salarioBase(new BigDecimal("4500000"))
                .build();

        Usuario guardado = usuario.toBuilder().idUsuario(1L).idRol(3).build();

        when(usuarioRepository.existsByCorreoElectronico("diego.rojas@ejemplo.com")).thenReturn(Mono.just(false));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(Mono.just(guardado));

        StepVerifier.create(usuarioUseCase.registrarUsuario(usuario))
                .expectNextMatches(u -> u.getIdUsuario().equals(1L) && u.getIdRol().equals(3))
                .verifyComplete();

        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deberiaRechazarCorreoDuplicado() {
        Usuario usuario = Usuario.builder()
                .nombres("Diego")
                .apellidos("Rojas")
                .correoElectronico("diego.rojas@ejemplo.com")
                .salarioBase(new BigDecimal("4500000"))
                .build();

        when(usuarioRepository.existsByCorreoElectronico("diego.rojas@ejemplo.com")).thenReturn(Mono.just(true));

        StepVerifier.create(usuarioUseCase.registrarUsuario(usuario))
                .expectError(BusinessException.class)
                .verify();

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarSalarioFueraDeRango() {
        Usuario usuario = Usuario.builder()
                .nombres("Ana")
                .apellidos("Gomez")
                .correoElectronico("ana.gomez@ejemplo.com")
                .salarioBase(new BigDecimal("20000000"))
                .build();

        StepVerifier.create(usuarioUseCase.registrarUsuario(usuario))
                .expectError(BusinessException.class)
                .verify();

        verify(usuarioRepository, never()).existsByCorreoElectronico(any());
        verify(usuarioRepository, never()).save(any());
    }
}