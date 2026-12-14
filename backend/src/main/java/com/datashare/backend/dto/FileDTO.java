
package com.datashare.backend.dto;

import com.datashare.backend.entities.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FileDTO(
    @NotBlank
    String name,

    @NotNull
    User owner,

    @NotBlank
    String fileToken,

    @NotBlank
    String password,

    @NotNull
    @Positive
    Integer expirationDelay
) {}
