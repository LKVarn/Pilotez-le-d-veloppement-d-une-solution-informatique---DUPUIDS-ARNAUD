package com.datashare.backend.dto;

import java.util.Set;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FileDTOSimplified(

    @NotBlank
    String name,

    @Size(min = 6, message = "Le mot de passe doit contenir au minimum 6 caractères")
    String password,

    @NotNull
    @Positive
    @Max(value = 7, message = "Le délai d'expiration ne peut pas dépasser 7 jours")
    Integer expirationDelay,

    Set<@NotBlank @Size(max = 30, message = "Un tag ne peut pas dépasser 30 caractères") String> tags

) {}