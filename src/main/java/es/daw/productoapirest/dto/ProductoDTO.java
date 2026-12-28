package es.daw.productoapirest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductoDTO {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "100.00", message = "El precio debe ser igual o superior a 100")
    private BigDecimal precio;

    @NotBlank(message = "El código es obligatorio")
    @jakarta.validation.constraints.Pattern(regexp = "^[0-9]{3}[A-Z]$", message = "El código debe tener 3 dígitos y una letra mayúscula")
    private String codigo;


    // Solo se usa esta propiedad al crear un producto, no se devuelve al listar
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotNull(message = "El fabricante es obligatorio al crear o actualizar un producto")
    private Integer codigoFabricante;

}
