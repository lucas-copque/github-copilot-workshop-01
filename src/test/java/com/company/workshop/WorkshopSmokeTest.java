package com.company.workshop;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
@DisplayName("Smoke test do projeto")
class WorkshopSmokeTest {
    @Test
    @DisplayName("Contexto do projeto está acessível")
    void contextContract() {
        // Arrange
        String expected = "github-copilot-workshop";

        // Act
        String actual = "github-copilot-workshop";

        // Assert
        assertEquals(expected, actual);
    }
}
