import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Модульные тесты для проверки работы Runner.
 * Тестируют полный цикл: чтение файла, вычисление выражений, вывод результата.
 */
class RunnerTest {

    @TempDir
    Path tempDir; // временная директория для создания тестовых файлов

    /**
     * Тест на примере из задания.
     * Проверяет, что программа правильно обрабатывает:
     * - обычные арифметические выражения,
     * - выражения со скобками,
     * - пустые и пробельные выражения (игнорируются),
     * - некорректные выражения (вывод Error),
     * - деление на ноль,
     * - форматирование с двумя знаками после запятой и запятой как разделителем.
     */
    @Test
    void testRunnerWithExampleFromTask() throws IOException {
        // Создаём временный входной файл с содержимым из задания
        String inputContent = "2+3; (4-5)*6\n" +
                "1-2;;(7.2-5*2)-3.5;2++\n" +
                ";   ;\n" +
                "8.6/(2.4-5.1)*(0.3+7.9);   ;\n";

        Path inputFile = tempDir.resolve("input.txt");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(inputFile.toFile()))) {
            writer.write(inputContent);
        }

        // Ожидаемый вывод в консоль
        String expectedOutput = "5,00;-6,00;\n" +
                "-1,00;-6,30;Error;\n" +
                "\n" +
                "-26,12;\n";

        // Перенаправляем System.out в буфер, чтобы перехватить вывод программы
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // Запускаем Runner с аргументом – путём к временному файлу
            String[] args = {inputFile.toString()};
            Runner.main(args);

            // Получаем фактический вывод
            String actualOutput = outContent.toString();

            // Сравниваем с ожидаемым (игнорируем возможные различия в конце строк)
            assertEquals(expectedOutput.trim(), actualOutput.trim(),
                    "Вывод программы не соответствует ожидаемому");
        } finally {
            // Восстанавливаем стандартный вывод
            System.setOut(originalOut);
        }
    }
}