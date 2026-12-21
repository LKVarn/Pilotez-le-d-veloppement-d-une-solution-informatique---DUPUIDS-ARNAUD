
package com.datashare.backend.dto;

import java.time.LocalDateTime;
import java.util.Set;

import com.datashare.backend.entities.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FileDTO(

    Long id,

    String name,

    User owner,

    String fileToken,

    @Size(min = 6, message = "Le mot de passe doit contenir au minimum 6 caractères")
    String password,

    @Positive
    Integer expirationDelay,

    LocalDateTime createdAt,

    boolean expired,

    Set<@NotBlank @Size(max = 30, message = "Un tag ne peut pas dépasser 30 caractères") String> tags

) {}
