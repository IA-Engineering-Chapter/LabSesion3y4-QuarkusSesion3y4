package com.andres.course.claude.quarkus.quarkusapi.app.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

// createdAt y updatedAt son de solo lectura: se devuelven para mostrarlas y filtrar, pero se ignoran al recibir
public record CustomerDto(
        Long id,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede tener más de {max} caracteres")
        String name,
        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 80, message = "El apellido no puede tener más de {max} caracteres")
        String lastName,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 150, message = "El email no puede tener más de {max} caracteres")
        String email,
        @Pattern(regexp = "^\\+?[0-9]{7,15}$",
                message = "El teléfono debe tener entre 7 y 15 dígitos, con + opcional al inicio y sin espacios ni guiones")
        @Schema(nullable = true, pattern = "^\\+?[0-9]{7,15}$", maxLength = 16,
                description = "Teléfono opcional. En PUT, omitirlo, enviarlo null o \"\" borra el anterior")
        String phone,
        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        LocalDateTime createdAt,
        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        LocalDateTime updatedAt) {

    // Solo "" se convierte a null; espacios y otros textos conservan su formato para la validación
    public CustomerDto {
        if ("".equals(phone)) {
            phone = null;
        }
    }

    // Constructores existentes: siguen creando o leyendo clientes sin teléfono
    public CustomerDto(Long id, String name, String lastName, String email) {
        this(id, name, lastName, email, null, null, null);
    }

    public CustomerDto(Long id, String name, String lastName, String email, String phone) {
        this(id, name, lastName, email, phone, null, null);
    }
}
