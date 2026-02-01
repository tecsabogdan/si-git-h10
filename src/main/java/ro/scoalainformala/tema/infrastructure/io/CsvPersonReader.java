package ro.scoalainformala.tema.infrastructure.io;
import ro.scoalainformala.tema.application.port.PersonReader;
import ro.scoalainformala.tema.model.Person;
import ro.scoalainformala.tema.validation.PersonValidator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;


public class CsvPersonReader implements PersonReader {
    private final PersonValidator validator;

    public CsvPersonReader(PersonValidator validator) {
        this.validator = validator;
    }

    @Override
    public List<Person> read(Path input) {
        try {
            return Files.readAllLines(input).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .map(this::parse)
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to read input file", e);
        }
    }

    private Person parse(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid CSV line: " + line);
        }

        String firstName = parts[0].trim();
        String lastName = parts[1].trim();
        LocalDate dob = LocalDate.parse(parts[2].trim());

        validator.validate(firstName, lastName, dob);
        return new Person(firstName, lastName, dob);
    }
}