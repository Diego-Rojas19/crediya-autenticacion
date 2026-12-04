package co.com.bancolombia.r2dbc;

import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.r2dbc.entity.UsuarioEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapper;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioRepositoryAdapterTest {

    @Mock
    private UsuarioReactiveRepository repository;

    @Mock
    private ObjectMapper mapper;

    private UsuarioRepositoryAdapter adapter;

    private Usuario usuario;
    private UsuarioEntity entity;

    @BeforeEach
    void setUp() {
        adapter = new UsuarioRepositoryAdapter(repository, mapper);
        usuario = Usuario.builder()
                .idUsuario(1L)
                .nombres("Diego")
                .apellidos("Rojas")
                .fechaNacimiento(LocalDate.of(1998, 5, 15))
                .direccion("Calle 10 # 20-30")
                .telefono("3001234567")
                .correoElectronico("diego.rojas@ejemplo.com")
                .salarioBase(new BigDecimal("4500000"))
                .idRol(3)
                .build();

        entity = UsuarioEntity.builder()
                .idUsuario(1L)
                .nombres("Diego")
                .apellidos("Rojas")
                .fechaNacimiento(LocalDate.of(1998, 5, 15))
                .direccion("Calle 10 # 20-30")
                .telefono("3001234567")
                .correoElectronico("diego.rojas@ejemplo.com")
                .salarioBase(new BigDecimal("4500000"))
                .idRol(3)
                .build();
    }

    @Test
    void deberiaGuardarUsuario() {
        when(mapper.map(usuario, UsuarioEntity.class)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(Mono.just(entity));
        when(mapper.map(entity, Usuario.class)).thenReturn(usuario);

        StepVerifier.create(adapter.save(usuario))
                .expectNextMatches(u -> u.getIdUsuario().equals(1L) && "diego.rojas@ejemplo.com".equals(u.getCorreoElectronico()))
                .verifyComplete();
    }

    @Test
    void deberiaVerificarExistenciaPorCorreo() {
        when(repository.existsByCorreoElectronico("diego.rojas@ejemplo.com")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsByCorreoElectronico("diego.rojas@ejemplo.com"))
                .expectNext(true)
                .verifyComplete();
    }
}