package booking;

import java.time.LocalDate;
import java.time.LocalTime;

record Booking(int id, String customerId, String name, String phone, String registration,
               String model, String service, LocalDate date, String time) {
    void validate() {
        required(customerId, "Customer ID", 20);
        required(name, "Customer name", 100);
        required(phone, "Phone number", 20);
        int digits = phone.replaceAll("[^0-9]", "").length();
        if (!phone.matches("\\+?(?:\\([0-9]+\\)|[0-9]+)(?:[ .-]?(?:\\([0-9]+\\)|[0-9]+))*")
                || digits < 7 || digits > 15)
            throw new IllegalArgumentException("Enter a phone number with 7 to 15 digits.");
        required(registration, "Registration", 20);
        if (!registration.matches("[A-Za-z0-9]+(?:[ -][A-Za-z0-9]+)*") || registration.length() < 2)
            throw new IllegalArgumentException("Use letters or digits with optional spaces or hyphens for the plate.");
        required(model, "Vehicle make and model", 100);
        required(service, "Service type", 50);
        if (date == null || date.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Choose today or a later date.");
        if (time == null || !time.matches("(?:0[89]|1[0-6]):(?:00|30)"))
            throw new IllegalArgumentException("Choose an appointment time.");
        if (date.equals(LocalDate.now()) && !LocalTime.parse(time).isAfter(LocalTime.now()))
            throw new IllegalArgumentException("Choose a future time or a later date.");
    }

    private static void required(String value, String field, int max) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(field + " is required.");
        if (value.length() > max)
            throw new IllegalArgumentException(field + " allows up to " + max + " characters.");
    }
}
