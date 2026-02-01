package ro.scoalainformala.tema.service;

import ro.scoalainformala.tema.application.port.PersonReader;
import ro.scoalainformala.tema.application.port.PersonWriter;
import ro.scoalainformala.tema.model.Person;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public class BirthdayFilterApp {

    private final PersonReader reader;
    private final PersonWriter writer;

    public BirthdayFilterApp(PersonReader reader, PersonWriter writer) {
        this.reader = reader;
        this.writer = writer;
    }

    public void process(Path input, int month, Path output) {
        List<Person> filtered = reader.read(input).stream()
                .filter(p -> p.getBirthDate().getMonthValue() == month)
                .sorted(Comparator
                        .comparing(Person::getLastName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Person::getFirstName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        writer.write(output, filtered);
    }
}
