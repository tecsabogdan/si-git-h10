package ro.scoalainformala.tema.application.port;

import ro.scoalainformala.tema.model.Person;


import java.nio.file.Path;
import java.util.List;

public interface PersonWriter {
    void write(Path output, List<Person> people);
}
