package com.gym.crm;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void testMainMethodStartsContextSuccessfully() {
        // Instantiate the Main class to cover the default constructor
        Main mainApp = new Main();
        assertNotNull(mainApp);

        // Run the main method to cover the execution lines
        assertDoesNotThrow(() -> Main.main(new String[]{}));
    }
}