package com.datashare.backend.dto;

import com.datashare.backend.entities.User;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FileDTO {
	@NotBlank
    private String name;
	@NotBlank
    private User owner;
    @NotBlank
    private String fileToken;
    @NotBlank
    private String password;
    @NotBlank
    private Integer expirationDelay;

}
