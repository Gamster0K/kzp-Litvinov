package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Entry point for the variant 12 nursery CLI application.
 */
public final class Main {
    private static final String DEFAULT_INPUT = "data/input.csv";
    private static final String DEFAULT_OUTPUT = "out/report.txt";

    private Main() {
    }

    /**
     * Runs the CLI application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        String inputPath = DEFAULT_INPUT;
        String outputPath = DEFAULT_OUTPUT;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--help", "-h" -> {
                    printHelp();
                    return;
                }
                case "--version", "-v" -> {
                    System.out.println(BuildInfo.version());
                    return;
                }
                case "--input" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("Помилка: не вказано значення після --input");
                        System.exit(1);
                        return;
                    }
                    inputPath = args[++i];
                }
                case "--output" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("Помилка: не вказано значення після --output");
                        System.exit(1);
                        return;
                    }
                    outputPath = args[++i];
                }
                default -> {
                    System.err.println("Невідомий аргумент: " + arg);
                    printHelp();
                    System.exit(1);
                    return;
                }
            }
        }

        NurseryAnalyzer analyzer = new NurseryAnalyzer();

        try {
            List<String> lines = FileReport.readLines(Path.of(inputPath));
            NurserySummary summary = analyzer.analyze(lines);
            String report = analyzer.formatReport(summary);
            System.out.print(report);
            FileReport.writeReport(Path.of(outputPath), report);
        } catch (IOException ex) {
            System.err.println("Помилка роботи з файлом: " + ex.getMessage());
            System.exit(1);
        }
    }

    private static void printHelp() {
        System.out.println("Використання: java -jar app.jar [параметри]");
        System.out.println("  --help, -h             Довідка по параметрах");
        System.out.println("  --version, -v          Версія та номер збірки");
        System.out.println("  --input <шлях>         Вхідний CSV-файл (за замовчуванням: data/input.csv)");
        System.out.println("  --output <шлях>        Вихідний файл звіту (за замовчуванням: out/report.txt)");
    }
}