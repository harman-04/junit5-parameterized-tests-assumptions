// Importing JUnit 5 assertions and assumptions.
// Assertions are used to check expected results.
// Assumptions are used to skip tests if certain conditions are not met.
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;          // Allows running the same test with multiple inputs.
import org.junit.jupiter.params.provider.CsvSource;       // Provides multiple sets of input/output values.
import org.junit.jupiter.params.provider.ValueSource;     // Provides multiple input values.

// @DisplayName gives a human-readable name to the test class.
@DisplayName("Advanced User Service Tests")
public class UserServiceTest {

    // Create a UserService object to test.
    UserService service = new UserService();

    /**
     * Parameterized Test #1:
     * Checks multiple invalid usernames.
     *
     * @ValueSource provides a list of strings (invalid usernames).
     * Each string is passed into the test method one by one.
     */
    @ParameterizedTest
    @DisplayName("Check multiple invalid usernames")
    @ValueSource(strings = {"abc", "test", "j5", ""})
    void testInvalidUsernames(String name) {
        // Assert that each username is invalid.
        assertFalse(service.isValidUser(name), "Username [" + name + "] should be invalid");
    }

    /**
     * Parameterized Test #2:
     * Checks discounts for different ages.
     *
     * @CsvSource provides multiple sets of input (age) and expected output (discount).
     * Each row is tested separately.
     */
    @ParameterizedTest
    @CsvSource({
            "25, 0",   // age 25 -> 0% discount
            "65, 20",  // age 65 -> 20% discount
            "70, 20"   // age 70 -> 20% discount
    })
    void testDiscounts(int age, int expectedDiscount) {
        // Assert that the discount returned matches the expected value.
        assertEquals(expectedDiscount, service.getDiscount(age));
    }

    /**
     * Regular Test:
     * Runs only if the operating system is Windows.
     *
     * @assumeTrue:
     * - If the condition is false, the test is skipped (not failed).
     * - Useful for OS-specific or environment-specific tests.
     */
    @Test
    void testOnlyOnWindows() {
        String os = System.getProperty("os.name"); // Get the current OS name.

        // Skip test if not running on Windows.
        assumeTrue(os.contains("Windows"), "Skipping test: Not on Windows OS");

        // If running on Windows, execute the test logic.
        System.out.println("Running Windows-specific logic...");
        assertTrue(true); // Dummy assertion just to confirm test runs.
    }
}