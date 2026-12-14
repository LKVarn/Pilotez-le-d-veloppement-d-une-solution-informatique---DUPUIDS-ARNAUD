package com.datashare.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FileDTOSimplified(

    @NotBlank
    String name,

    @NotBlank
    String password,

    @NotNull
    @Positive
    Integer expirationDelay
) {}
