package co.com.bancolombia.config;

import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import co.com.bancolombia.usecase.usuario.UsuarioUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

@SpringJUnitConfig(UseCasesConfigTest.TestConfig.class)
class UseCasesConfigTest {

    @Autowired
    private UsuarioUseCase usuarioUseCase;

    @Test
    void deberiaCrearBeanUsuarioUseCase() {
        assertNotNull(usuarioUseCase);
    }

    @Configuration
    @Import(UseCasesConfig.class)
    static class TestConfig {

        @Bean
        public UsuarioRepository usuarioRepository() {
            return mock(UsuarioRepository.class);
        }
    }
}