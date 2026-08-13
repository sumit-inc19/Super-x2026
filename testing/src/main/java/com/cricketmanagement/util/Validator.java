package com.cricketmanagement.util;

// This class checks whether the user has typed correct values in each field.
// Every method returns true if the value is acceptable, false if it is not.
// The regex pattern is explained in a comment above each method.

public class Validator {

    // Letters and spaces only, between 2 and 50 characters.
    // Example of valid input : "Rohit Sharma"
    // Example of invalid input: "R0h!t" (contains digit and special character)
    public static boolean isValidName(String value) {
        return value.matches("[a-zA-Z ]{2,50}");
    }

    // Standard email format: something @ domain . extension
    // Example of valid input : "player@cricket.com"
    // Example of invalid input: "playeratcricket.com" (missing @)
    public static boolean isValidEmail(String value) {
        return value.matches("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");
    }

    // At least 6 characters — any characters are allowed.
    // Example of valid input : "abc123"
    // Example of invalid input: "abc" (only 3 characters)
    public static boolean isValidPassword(String value) {
        return value.matches(".{6,}");
    }

    // Exactly 10 digits, no spaces or dashes.
    // Example of valid input : "9876543210"
    // Example of invalid input: "987654" (only 6 digits)
    public static boolean isValidMobile(String value) {
        return value.matches("[0-9]{10}");
    }

    // Date must follow the format YYYY-MM-DD.
    // Example of valid input : "2000-06-15"
    // Example of invalid input: "15-06-2000" (wrong order)
    public static boolean isValidDate(String value) {
        return value.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    // Jersey number: 1 to 3 digits only, no letters.
    // Example of valid input : "7" or "99" or "100"
    // Example of invalid input: "7A" (contains a letter)
    public static boolean isValidJerseyNumber(String value) {
        return value.matches("[0-9]{1,3}");
    }

    // City name: letters and spaces only, between 2 and 50 characters.
    // Example of valid input : "Mumbai" or "New Delhi"
    // Example of invalid input: "Mumbai123" (contains digits)
    public static boolean isValidCity(String value) {
        return value.matches("[a-zA-Z ]{2,50}");
    }

    // Team or tournament name: letters, numbers, and spaces, 2 to 50 characters.
    // Example of valid input : "Mumbai Indians" or "IPL 2024"
    // Example of invalid input: "M" (too short)
    public static boolean isValidTeamName(String value) {
        return value.matches("[a-zA-Z0-9 ]{2,50}");
    }

    // Venue: letters, numbers, spaces, commas, dots — 2 to 100 characters.
    // Example of valid input : "Wankhede Stadium, Mumbai"
    // Example of invalid input: "W" (too short)
    public static boolean isValidVenue(String value) {
        return value.matches("[a-zA-Z0-9 .,\\-]{2,100}");
    }

    // Match time in HH:MM format (24-hour clock).
    // Example of valid input : "14:30"
    // Example of invalid input: "2:30 PM" (wrong format)
    public static boolean isValidTime(String value) {
        return value.matches("\\d{2}:\\d{2}");
    }

    // Cricket stats like runs, wickets, catches — whole numbers only, 0 or more.
    // Example of valid input : "0" or "75" or "150"
    // Example of invalid input: "-5" or "abc"
    public static boolean isValidStat(String value) {
        return value.matches("[0-9]+");
    }

    // Overs bowled: whole number, or whole number with a dot and one digit (0–5).
    // Example of valid input : "4" or "4.3"
    // Example of invalid input: "4.6" (6 balls in an over is invalid)
    public static boolean isValidOvers(String value) {
        return value.matches("[0-9]+(\\.[0-5])?");
    }
}
