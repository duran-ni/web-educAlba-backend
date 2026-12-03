package dev.duran.web_educAlba_backend.academy.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

// Datos de entrada para crear o actualizar un alumno
public record StudentRequest(

    @NotBlank
    String firstName,

    @NotBlank
    String lastName,

    String serviceOfInterest,

    @NotNull
    EducationalStage educationalStage,

    // Opcionales: la administradora puede no conocerlos todavia al dar de
    // alta al alumno, y completarlos mas tarde editando su ficha
    @Positive
    Integer age,

    @Pattern(regexp = "^[6789][0-9]{8}$", message = "El telefono debe tener 9 digitos y empezar por 6, 7, 8 o 9")
    String phone
) {

}
