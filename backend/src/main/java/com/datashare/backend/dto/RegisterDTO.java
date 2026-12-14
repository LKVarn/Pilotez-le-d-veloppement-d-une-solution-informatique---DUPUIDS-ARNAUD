
package com.datashare.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterDTO(
    @NotBlank
    String firstName,

    @NotBlank
    String lastName,

    @NotBlank
    String login,

    @NotBlank
    String password
) {}
