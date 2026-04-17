import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

/*
Класс, отвечающий за чтение выражений из файла, их вычисление и вывод результатов.
Работает с потоками ввода-вывода.
*/
public class ExpressionsEvaluator {
    private final StringCalculator calc;   // калькулятор для вычислений
    private final BufferedReader reader;   // источник выражений (файл)
    private final PrintWriter writer;      // приёмник результатов (консоль или файл)

    /**
    * Конструктор, инициализирующий потоки.
    * @param calc   экземпляр калькулятора
    * @param reader поток для чтения (обычно FileReader, обёрнутый в BufferedReader)
    * @param writer поток для записи (например, PrintWriter с System.out)
    */

    public ExpressionsEvaluator(StringCalculator calc, BufferedReader reader, PrintWriter writer) {
        this.calc = calc;
        this.reader = reader;
        this.writer = writer;
    }

    /**
    * Основной метод: читает файл построчно, разбивает каждую строку на выражения
    * (разделитель ';'), вычисляет непустые выражения и выводит результаты.
    * Результаты каждого выражения выводятся с двумя знаками после запятой,
    * десятичный разделитель – запятая. После каждого непустого выражения
    * ставится точка с запятой. Если в строке не было ни одного непустого выражения,
    * выводится пустая строка.
    */

    public void readAndEvaluate() throws IOException {
        String line;
        // Форматтер для вывода с двумя знаками после запятой и запятой в качестве разделителя
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("0.00", symbols);

        while ((line = reader.readLine()) != null) {
            // Разбиваем строку на выражения по символу ';'
            String[] expressions = line.split(";", -1); // -1 сохраняет пустые токены
            List<String> results = new ArrayList<>();

            for (String expr : expressions) {
                // Удаляем пробелы в начале и конце (внутри выражений пробелов быть не должно, но пустые выражения могут состоять из пробелов)
                String trimmed = expr.trim();
                if (trimmed.isEmpty()) {
                    continue; // игнорируем пустые и пробельные выражения
                }
                try {
                    double value = calc.calculate(trimmed);
                    results.add(df.format(value));
                } catch (WrongExpression e) {
                    results.add("Error");
                }
            }

            // Вывод результатов для текущей строки
            if (results.isEmpty()) {
                writer.println(); // пустая строка
            } else {
                for (String res : results) {
                    writer.print(res + ";");
                }
                writer.println();
            }
            writer.flush(); // гарантируем вывод (особенно важно при записи в файл)
        }
    }
}