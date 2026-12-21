
package com.datashare.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterDTO(
    @NotBlank
    String firstName,

    @NotBlank
    String lastName,

    @NotBlank
    String username,

    @NotBlank
    @Email(message = "L'adresse email n'est pas valide")
    @Size(max = 255, message = "L'adresse email est trop longue")
    String email,

    @NotBlank
    @Size(min = 8, message = "Le mot de passe doit contenir au minimum 8 caractères")
    String password
) {}
