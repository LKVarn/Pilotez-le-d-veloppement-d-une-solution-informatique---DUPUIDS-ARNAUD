
package com.datashare.backend.dto;

import com.datashare.backend.entities.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FileDTO(

    String name,

    User owner,

    String fileToken,

    @Size(min = 6, message = "Le mot de passe doit contenir au minimum 6 caractères")
    String password,

    @Positive
    Integer expirationDelay
) {}
