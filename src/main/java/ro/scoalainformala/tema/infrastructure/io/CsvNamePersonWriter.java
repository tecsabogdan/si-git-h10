package ro.scoalainformala.tema.infrastructure.io;

import ro.scoalainformala.tema.application.port.PersonWriter;
import ro.scoalainformala.tema.model.Person;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvNamePersonWriter implements PersonWriter {

    @Override
    public void write(Path output, List<Person> people) {
        try {
            Files.write(output, people.stream()
                    .map(p -> p.getFirstName() + "," + p.getLastName())
                    .toList());
        } catch (Exception e) {
            throw new RuntimeException("Failed to write output file", e);
        }
    }
}