package com.gym.crm.util;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ProfileUtilsTest {

    private final ProfileUtils profileUtils = new ProfileUtils();

    @Test
    void testGenerateUsername_NoDuplicates() {
        // GIVEN
        List<String> existing = List.of("Jane.Smith", "Adam.Levine");

        // WHEN
        String username = profileUtils.generateUsername("John", "Doe", existing);

        // THEN
        assertEquals("John.Doe", username, "Username should be base name if no duplicates exist");
    }

    @Test
    void testGenerateUsername_WithDuplicates() {
        // GIVEN
        List<String> existing = List.of("John.Doe", "John.Doe1", "John.Doe2");

        // WHEN
        String username = profileUtils.generateUsername("John", "Doe", existing);

        // THEN
        assertEquals("John.Doe3", username, "Username should append next available number");
    }

    @Test
    void testGeneratePassword() {
        // WHEN
        String password = profileUtils.generatePassword();

        // THEN
        assertNotNull(password);
        assertEquals(10, password.length(), "Password must be exactly 10 characters");
    }
}