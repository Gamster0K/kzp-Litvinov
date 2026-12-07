package ua.lpnu.kzp;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/** Головний клас консольного застосунку для обробки даних розсадника рослин. */
public final class Main {

    private static final Path DEFAULT_INPUT = Path.of("data", "input.csv");
    private static final Path DEFAULT_OUTPUT = Path.of("out", "report.txt");

    private Main() {
    }

    /**
     * Точка входу до програми.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        PrintStream utf8Out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream utf8Err = new PrintStream(System.err, true, StandardCharsets.UTF_8);

        int exitCode = run(args, utf8Out, utf8Err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    /**
     * Виконує розбір аргументів CLI, читання файла, обчислення та запис звіту.
     *
     * @param args аргументи командного рядка
     * @param out потік стандартного виводу
     * @param err потік виводу помилок
     * @return код завершення (0 при успіху, 1 при помилці)
     */
    static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == 1 && "--version".equals(args[0])) {
            out.printf("%s%n", BuildInfo.version());
            return 0;
        }
        if (args.length == 1 && "--help".equals(args[0])) {
            printHelp(out);
            return 0;
        }

        Path inputPath = DEFAULT_INPUT;
        Path outputPath = DEFAULT_OUTPUT;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--help" -> {
                    printHelp(out);
                    return 0;
                }
                case "--version" -> {
                    out.printf("%s%n", BuildInfo.version());
                    return 0;
                }
                case "--input" -> {
                    if (i + 1 >= args.length) {
                        err.printf("Помилка: після --input потрібно вказати шлях до файла.%n");
                        return 1;
                    }
                    inputPath = Path.of(args[++i]);
                }
                case "--output" -> {
                    if (i + 1 >= args.length) {
                        err.printf("Помилка: після --output потрібно вказати шлях до файла.%n");
                        return 1;
                    }
                    outputPath = Path.of(args[++i]);
                }
                default -> {
                    err.printf("Невідомий аргумент: %s. Використайте --help для довідки.%n", args[i]);
                    return 1;
                }
            }
        }

        try {
            List<String> lines = FileReport.readLines(inputPath);
            NurseryAnalyzer.AnalysisResult result = NurseryAnalyzer.analyze(lines);
            String report = NurseryAnalyzer.formatReport(result);

            out.print(report);
            FileReport.writeReport(outputPath, report);
            return 0;
        } catch (IOException exception) {
            err.printf("Помилка роботи з файлом: %s%n", exception.getMessage());
            return 1;
        }
    }

    private static void printHelp(PrintStream out) {
        out.printf("Використання: java -jar kzp-litvinov-1.0.0.jar [--help] [--version] [--input <файл>] [--output <файл>]%n");
        out.printf("  --help            показати цю довідку%n");
        out.printf("  --version         вивести версію програми та номер збірки%n");
        out.printf("  --input <файл>    шлях до вхідного CSV (за замовчуванням: data/input.csv)%n");
        out.printf("  --output <файл>   шлях до файла звіту (за замовчуванням: out/report.txt)%n");
    }
}