package ro.scoalainformala.tema.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.scoalainformala.tema.application.port.PersonReader;
import ro.scoalainformala.tema.application.port.PersonWriter;
import ro.scoalainformala.tema.model.Person;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BirthdayFilterAppTest {

    private List<Person> people;

    private static final Comparator<Person> APP_COMPARATOR =
            Comparator.comparing(Person::getLastName, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Person::getFirstName, String.CASE_INSENSITIVE_ORDER);

    @BeforeEach
    void setUp() {
        people = List.of(
                new Person("Teodora", "Cernat", LocalDate.of(1990, 3, 21)),
                new Person("Radu", "Balan", LocalDate.of(2001, 3, 2)),
                new Person("Ileana", "Dragoescu", LocalDate.of(1999, 11, 10)),
                new Person("Catalin", "Ionescanu", LocalDate.of(2000, 3, 1)),
                new Person("Anca", "Zamfirescu", LocalDate.of(1988, 3, 30)),
                new Person("Sorin", "Mihailescu", LocalDate.of(1987, 3, 5)),
                new Person("Daria", "Vulpe", LocalDate.of(1995, 7, 1))
        );
    }

    @Test
    void filterPeopleByMonth() {
        int targetMonth = 3;

        PersonReader reader = new StubPersonReader(people);
        CapturingPersonWriter writer = new CapturingPersonWriter();
        BirthdayFilterApp app = new BirthdayFilterApp(reader, writer);

        long expectedCount = people.stream()
                .filter(p -> p.getBirthDate().getMonthValue() == targetMonth)
                .count();

        app.process(Path.of("in.csv"), targetMonth, Path.of("out.csv"));

        assertEquals(expectedCount, writer.capturedPeople.size());
        assertTrue(writer.capturedPeople.stream()
                .allMatch(p -> p.getBirthDate().getMonthValue() == targetMonth));
    }

    @Test
    void sortAlphabeticalByLastNameThenFirstName() {
        int targetMonth = 3;

        PersonReader reader = new StubPersonReader(people);
        CapturingPersonWriter writer = new CapturingPersonWriter();
        BirthdayFilterApp app = new BirthdayFilterApp(reader, writer);

        app.process(Path.of("in.csv"), targetMonth, Path.of("out.csv"));

        assertIsSorted(writer.capturedPeople, APP_COMPARATOR);
    }

    @Test
    void filterByMonthThenSortAlphabetically() {
        int targetMonth = 3;

        PersonReader reader = new StubPersonReader(people);
        CapturingPersonWriter writer = new CapturingPersonWriter();
        BirthdayFilterApp app = new BirthdayFilterApp(reader, writer);

        List<Person> expected = people.stream()
                .filter(p -> p.getBirthDate().getMonthValue() == targetMonth)
                .sorted(APP_COMPARATOR)
                .toList();

        app.process(Path.of("in.csv"), targetMonth, Path.of("out.csv"));

        assertEquals(expected, writer.capturedPeople);
        assertIsSorted(writer.capturedPeople, APP_COMPARATOR);
    }

    @Test
    void sortAlphabeticalCaseInsensitive() {

        List<Person> mixedCasePeople = List.of(
                new Person("alexandru", "ionescanu", LocalDate.of(1990, 3, 10)),
                new Person("Alexandru", "Ionescanu", LocalDate.of(1991, 3, 11)),
                new Person("Bogdan", "BALAN", LocalDate.of(1989, 3, 5)),
                new Person("bogdan", "balan", LocalDate.of(1992, 3, 6))
        );

        PersonReader reader = new StubPersonReader(mixedCasePeople);
        CapturingPersonWriter writer = new CapturingPersonWriter();
        BirthdayFilterApp app = new BirthdayFilterApp(reader, writer);

        app.process(Path.of("in.csv"), 3, Path.of("out.csv"));

        assertIsSorted(writer.capturedPeople, APP_COMPARATOR);
    }

    private static void assertIsSorted(List<Person> list, Comparator<Person> comparator) {
        for (int i = 0; i < list.size() - 1; i++) {
            Person current = list.get(i);
            Person next = list.get(i + 1);

            int cmp = comparator.compare(current, next);
            int finalI = i;
            assertTrue(cmp <= 0,
                    () -> "List is not sorted at index " + finalI +
                            ": " + current.getLastName() + "," + current.getFirstName() +
                            " > " + next.getLastName() + "," + next.getFirstName());
        }
    }

    private static final class StubPersonReader implements PersonReader {
        private final List<Person> people;

        private StubPersonReader(List<Person> people) {
            this.people = people;
        }

        @Override
        public List<Person> read(Path input) {
            return people;
        }
    }

    private static final class CapturingPersonWriter implements PersonWriter {
        private List<Person> capturedPeople = List.of();

        @Override
        public void write(Path output, List<Person> people) {
            this.capturedPeople = (people == null)
                    ? List.of()
                    : new ArrayList<>(people);
        }
    }
}