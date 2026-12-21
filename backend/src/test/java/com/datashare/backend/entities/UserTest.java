
package com.datashare.backend.entities;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Collection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    void testNoArgsConstructor() {
        assertNotNull(user);
    }

    @Test
    void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();

        User newUser = new User(
            1L,
            "John",
            "Doe",
            "johndoe@mail.com",
            "password123",
            now,
            now
        );

        assertEquals(1L, newUser.getId());
        assertEquals("John", newUser.getFirstName());
        assertEquals("Doe", newUser.getLastName());
        assertEquals("johndoe@mail.com", newUser.getEmail());
        assertEquals("johndoe@mail.com", newUser.getUsername());
        assertEquals("password123", newUser.getPassword());
        assertEquals(now, newUser.getCreated_at());
        assertEquals(now, newUser.getUpdated_at());
    }

    @Test
    void testSettersAndGetters() {
        LocalDateTime now = LocalDateTime.now();

        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("johndoe@mail.com");
        user.setPassword("password123");
        user.setCreated_at(now);
        user.setUpdated_at(now);

        assertEquals(1L, user.getId());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals("johndoe@mail.com", user.getEmail());
        assertEquals("johndoe@mail.com", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertEquals(now, user.getCreated_at());
        assertEquals(now, user.getUpdated_at());
    }

    @Test
    void testGetAuthorities() {
        Collection<? extends GrantedAuthority> authorities =
            user.getAuthorities();

        assertNotNull(authorities);
        assertTrue(authorities.isEmpty());
    }

    @Test
    void testUserDetailsMethods() {
        User testUser = createUser();

        assertEquals("johndoe@mail.com", testUser.getUsername());
        assertEquals("password123", testUser.getPassword());

        assertTrue(testUser.isAccountNonExpired());
        assertTrue(testUser.isAccountNonLocked());
        assertTrue(testUser.isCredentialsNonExpired());
        assertTrue(testUser.isEnabled());
    }

    @Test
    void testEqualsAndHashCode() {
        User user1 = createUser();
        User user2 = createUser();

        assertEquals(user1, user2);
        assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    void testToString() {
        user.setEmail("johndoe@mail.com");

        assertTrue(user.toString().contains("johndoe@mail.com"));
    }

    private User createUser() {
        LocalDateTime now = LocalDateTime.now();

        return new User(
            1L,
            "John",
            "Doe",
            "johndoe@mail.com",
            "password123",
            now,
            now
        );
    }
}
