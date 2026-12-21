package com.datashare.backend.mapper;

import com.datashare.backend.dto.RegisterDTO;
import com.datashare.backend.entities.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-21T22:06:20+0100",
    comments = "version: 1.6.3, compiler: Eclipse JDT (IDE) 3.46.100.v20260826-1225, environment: Java 25.0.4.1 (Eclipse Adoptium)"
)
@Component
public class UserDtoMapperImpl implements UserDtoMapper {

    @Override
    public User toEntity(RegisterDTO registerDTO) {
        if ( registerDTO == null ) {
            return null;
        }

        User user = new User();

        user.setFirstName( registerDTO.firstName() );
        user.setLastName( registerDTO.lastName() );
        user.setEmail( registerDTO.email() );
        user.setPassword( registerDTO.password() );

        return user;
    }

    @Override
    public RegisterDTO toDTO(User user) {
        if ( user == null ) {
            return null;
        }

        String firstName = null;
        String lastName = null;
        String email = null;
        String password = null;

        firstName = user.getFirstName();
        lastName = user.getLastName();
        email = user.getEmail();
        password = user.getPassword();

        RegisterDTO registerDTO = new RegisterDTO( firstName, lastName, email, password );

        return registerDTO;
    }
}
