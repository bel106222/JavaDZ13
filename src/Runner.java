/*
Главный класс, запускающий приложение.
Ожидает путь к входному файлу как аргумент командной строки.
Если аргумент не задан, используется файл "input.txt" в текущей директории.
*/

import java.io.*;

public class Runner {
    public static void main(String[] args) {
        String inputFileName = (args.length > 0) ? args[0] : "input.txt";

        // Создаём экземпляр калькулятора
        StringCalculator calculator = new Calculator();

        // Потоки для чтения и вывода
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFileName));
             PrintWriter writer = new PrintWriter(System.out, true)) { // auto-flush

            ExpressionsEvaluator evaluator = new ExpressionsEvaluator(calculator, reader, writer);
            evaluator.readAndEvaluate();

        } catch (FileNotFoundException e) {
            System.err.println("Файл не найден: " + inputFileName);
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
        }
    }
}