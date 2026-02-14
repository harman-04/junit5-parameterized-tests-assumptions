/**
 * This class simulates a simple user service.
 *
 * It contains methods to:
 * 1. Validate usernames.
 * 2. Calculate discounts based on age.
 */
public class UserService {

    /**
     * This method checks if a username is valid.
     *
     * Rules:
     * - Username must not be null.
     * - Username must have at least 5 characters.
     *
     * @param username - The username to validate.
     * @return true if valid, false otherwise.
     */
    public boolean isValidUser(String username) {
        return username != null && username.length() >= 5;
    }

    /**
     * This method calculates a discount based on age.
     *
     * Rules:
     * - Age cannot be negative (throws IllegalArgumentException if it is).
     * - If age > 60 → discount = 20%.
     * - Otherwise → discount = 0%.
     *
     * @param age - The age of the user.
     * @return discount percentage (20 or 0).
     */
    public int getDiscount(int age) {
        if (age < 0) {
            // Throw an exception if age is invalid.
            throw new IllegalArgumentException("Age cannot be negative!");
        }

        // Return 20 if age > 60, otherwise return 0.
        return age > 60 ? 20 : 0;
    }
}