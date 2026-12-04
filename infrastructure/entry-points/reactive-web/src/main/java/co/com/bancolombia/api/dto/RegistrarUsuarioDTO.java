package co.com.bancolombia.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RegistrarUsuarioDTO {
    private String nombres;
    private String apellidos;
    @JsonProperty("fecha_nacimiento")
    private LocalDate fechaNacimiento;
    private String direccion;
    private String telefono;
    @JsonProperty("correo_electronico")
    private String correoElectronico;
    @JsonProperty("salario_base")
    private BigDecimal salarioBase;
}
