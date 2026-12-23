package com.datashare.backend.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.datashare.backend.dto.RegisterDTO;
import com.datashare.backend.entities.User;

class UserDtoMapperTest {

    // Implémentation générée par MapStruct à la compilation
    private final UserDtoMapper mapper = new UserDtoMapperImpl();

    @Test
    void toEntity_copieLesChampsDuDto() {
        RegisterDTO dto = mock(RegisterDTO.class);
        when(dto.firstName()).thenReturn("Jean");
        when(dto.lastName()).thenReturn("Dupont");
        when(dto.email()).thenReturn("a@b.fr");
        when(dto.password()).thenReturn("secret");

        User user = mapper.toEntity(dto);

        assertEquals("Jean", user.getFirstName());
        assertEquals("Dupont", user.getLastName());
        assertEquals("a@b.fr", user.getEmail());
        assertEquals("secret", user.getPassword());
        assertNull(user.getId());
        assertNull(user.getCreated_at());
        assertNull(user.getUpdated_at());
    }

    @Test
    void toDTO_copieLesChampsDeLUtilisateur() {
        User user = new User();
        user.setFirstName("Jean");
        user.setLastName("Dupont");
        user.setEmail("a@b.fr");

        RegisterDTO dto = mapper.toDTO(user);

        assertEquals("Jean", dto.firstName());
        assertEquals("Dupont", dto.lastName());
        assertEquals("a@b.fr", dto.email());
    }

    @Test
    void toEntity_null() {
        assertNull(mapper.toEntity(null));
    }

    @Test
    void toDTO_null() {
        assertNull(mapper.toDTO(null));
    }
}