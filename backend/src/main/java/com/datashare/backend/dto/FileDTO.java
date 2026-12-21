package com.datashare.backend.dto;

import java.util.Set;

import com.datashare.backend.entities.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FileDTO(

    String name,

    User owner,

    String fileToken,

    @Size(min = 6, message = "Le mot de passe doit contenir au minimum 6 caractères")
    String password,

    @Positive
    Integer expirationDelay,

    Set<@NotBlank @Size(max = 30, message = "Un tag ne peut pas dépasser 50 caractères") String> tags
) {}