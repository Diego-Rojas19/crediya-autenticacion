package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.RegistrarUsuarioDTO;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.usecase.usuario.UsuarioUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class UsuarioHandler {

    private final UsuarioUseCase usuarioUseCase;

    public Mono<ServerResponse> registrarUsuario(ServerRequest request) {
        return request.bodyToMono(RegistrarUsuarioDTO.class)
                .doOnNext(dto -> log.info("Petición recibida para registrar usuario: {}", dto.getCorreoElectronico()))
                .map(dto -> Usuario.builder()
                        .nombres(dto.getNombres())
                        .apellidos(dto.getApellidos())
                        .fechaNacimiento(dto.getFechaNacimiento())
                        .direccion(dto.getDireccion())
                        .telefono(dto.getTelefono())
                        .correoElectronico(dto.getCorreoElectronico())
                        .salarioBase(dto.getSalarioBase())
                        .build())
                .flatMap(usuarioUseCase::registrarUsuario)
                .flatMap(usuarioGuardado -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(usuarioGuardado));
    }
}
