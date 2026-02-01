package ro.scoalainformala.tema.runner;

import ro.scoalainformala.tema.infrastructure.io.CsvNamePersonWriter;
import ro.scoalainformala.tema.infrastructure.io.CsvPersonReader;
import ro.scoalainformala.tema.validation.PersonValidator;
import ro.scoalainformala.tema.service.BirthdayFilterApp;

import java.nio.file.Path;

public class ApplicationRunner {
    public void run(String[] args) {
        System.out.println("Args length = " + args.length);
        try {
            execute(args);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Cause: " + e.getCause().getClass().getSimpleName() + " - " + e.getCause().getMessage());
            }
            System.exit(1);
        }
    }

    void execute(String[] args) {
        if (args == null || args.length != 3) {
            printUsage();
            return;
        }

        Path input = Path.of(args[0]);
        int month = parseMonth(args[1]);
        Path output = Path.of(args[2]);

        BirthdayFilterApp app = new BirthdayFilterApp(
                new CsvPersonReader(new PersonValidator()),
                new CsvNamePersonWriter()
        );

        app.process(input, month, output);

        System.out.println("Done. Output written to: " + output);
    }

    private int parseMonth(String value) {
        try {
            int m = Integer.parseInt(value);
            if (m < 1 || m > 12) {
                throw new IllegalArgumentException("Month must be between 1 and 12");
            }
            return m;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Month must be a number");
        }
    }

    private void printUsage() {
        System.out.println("Usage: java -jar app.jar <inputFile> <targetMonth 1-12> <outputFile>");
    }
}
