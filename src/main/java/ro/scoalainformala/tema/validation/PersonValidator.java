package ro.scoalainformala.tema.validation;

import java.time.LocalDate;

public class PersonValidator {
    public void validate(String firstName, String lastName, LocalDate dob) {
        if (firstName == null || firstName.isBlank())
            throw new IllegalArgumentException("First name is empty");
        if (lastName == null || lastName.isBlank())
            throw new IllegalArgumentException("Last name is empty");
        if (dob == null)
            throw new IllegalArgumentException("Date of birth is null");
    }
}