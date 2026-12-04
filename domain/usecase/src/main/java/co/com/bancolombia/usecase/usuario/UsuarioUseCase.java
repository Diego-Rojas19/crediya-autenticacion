package co.com.bancolombia.usecase.usuario;

import co.com.bancolombia.model.exception.BusinessException;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class UsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final BigDecimal SALARIO_MIN = BigDecimal.ZERO;
    private static final BigDecimal SALARIO_MAX = new BigDecimal("15000000");

    public Mono<Usuario> registrarUsuario(Usuario usuario) {
        return validarCampos(usuario)
                .flatMap(validado -> usuarioRepository.existsByCorreoElectronico(validado.getCorreoElectronico())
                        .flatMap(existe -> {
                            if (Boolean.TRUE.equals(existe)) {
                                return Mono.error(new BusinessException("El correo electrónico ya se encuentra registrado."));
                            }
                            if (validado.getIdRol() == null) {
                                validado.setIdRol(3);
                            }
                            return usuarioRepository.save(validado);
                        }));
    }

    private Mono<Usuario> validarCampos(Usuario u) {
        if (u == null) {
            return Mono.error(new BusinessException("Los datos del usuario son obligatorios."));
        }
        if (esVacio(u.getNombres()) || esVacio(u.getApellidos()) || esVacio(u.getCorreoElectronico()) || u.getSalarioBase() == null) {
            return Mono.error(new BusinessException("Los campos nombres, apellidos, correo_electronico y salario_base son obligatorios."));
        }
        if (!EMAIL_PATTERN.matcher(u.getCorreoElectronico()).matches()) {
            return Mono.error(new BusinessException("El formato del correo electrónico no es válido."));
        }
        if (u.getSalarioBase().compareTo(SALARIO_MIN) < 0 || u.getSalarioBase().compareTo(SALARIO_MAX) > 0) {
            return Mono.error(new BusinessException("El salario base debe estar entre 0 y 15.000.000."));
        }
        return Mono.just(u);
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
