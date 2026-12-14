package com.datashare.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

    @NotBlank
    String username,

    @NotBlank
    String password

) {}
