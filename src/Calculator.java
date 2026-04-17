import java.io.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

/*
Реализация калькулятора, использующая обратную польскую запись (ОПЗ).
Все вспомогательные методы – статические, так как состояние не требуется.
*/
public class Calculator implements StringCalculator {

    // Приоритеты операций для алгоритма сортировочной станции (Дейкстры)
    private static final int PRIORITY_OPEN_BRACKET = 1;  // '('
    private static final int PRIORITY_ADD_SUB = 2;       // '+' , '-'
    private static final int PRIORITY_MUL_DIV = 3;       // '*' , '/'
    private static final int PRIORITY_UNARY_MINUS = 4;   // унарный минус (особый маркер)

    /**
    * Преобразует инфиксное выражение в обратную польскую запись.
    * Между токенами вставляет пробелы для удобства последующего разбора.
    * @param expression исходное выражение (без пробелов)
    * @return строка в ОПЗ, где числа и операторы разделены пробелами
    * @throws WrongExpression при синтаксической ошибке
    */
    private static String polish(String expression) throws WrongExpression {
        // Стек для операторов и скобок
        Deque<String> stack = new ArrayDeque<>();
        // Результирующая строка (токены будут разделяться пробелом)
        StringBuilder output = new StringBuilder();

        // Разбиваем выражение на токены (числа, операторы, скобки)
        List<String> tokens = tokenize(expression);

        // Алгоритм сортировочной станции
        for (String token : tokens) {
            if (isNumber(token)) {
                // Операнд – сразу в выходную строку
                output.append(token).append(' ');
            } else if (token.equals("(")) {
                // Открывающая скобка – в стек
                stack.push(token);
            } else if (token.equals(")")) {
                // Закрывающая скобка – выталкиваем всё до '('
                while (!stack.isEmpty() && !stack.peek().equals("(")) {
                    output.append(stack.pop()).append(' ');
                }
                if (stack.isEmpty() || !stack.pop().equals("(")) {
                    throw new WrongExpression("Непарные скобки");
                }
            } else if (isOperator(token)) {
                // Оператор: выталкиваем операторы с приоритетом не ниже текущего
                int currentPriority = getPriority(token);
                while (!stack.isEmpty() && isOperator(stack.peek()) &&
                        getPriority(stack.peek()) >= currentPriority) {
                    output.append(stack.pop()).append(' ');
                }
                stack.push(token);
            } else {
                // Недопустимый токен (не число, не оператор, не скобка)
                throw new WrongExpression("Недопустимый символ: " + token);
            }
        }

        // Выталкиваем оставшиеся операторы
        while (!stack.isEmpty()) {
            String op = stack.pop();
            if (op.equals("(") || op.equals(")")) {
                throw new WrongExpression("Непарные скобки");
            }
            output.append(op).append(' ');
        }

        return output.toString().trim(); // убираем лишний пробел в конце
    }

    /**
    * Разбивает исходную строку на токены (числа, операторы, скобки).
    * Также обрабатывает унарный минус (заменяет на специальный токен "u_minus").
    * @param expr выражение без пробелов
    * @return список токенов
    * @throws WrongExpression если встречен недопустимый символ
    */
    private static List<String> tokenize(String expr) throws WrongExpression {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        int len = expr.length();

        while (i < len) {
            char ch = expr.charAt(i);
            if (Character.isDigit(ch) || ch == '.') {
                // Собираем число (целое или вещественное)
                StringBuilder num = new StringBuilder();
                boolean dotFound = false;
                while (i < len && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    if (expr.charAt(i) == '.') {
                        if (dotFound) {
                            throw new WrongExpression("Некорректное число: несколько точек");
                        }
                        dotFound = true;
                    }
                    num.append(expr.charAt(i));
                    i++;
                }
                tokens.add(num.toString());
            } else if (isOperatorChar(ch)) {
                // Определяем, унарный ли это минус
                if (ch == '-' && (i == 0 || isOperatorOrOpenBracket(tokens.get(tokens.size() - 1)))) {
                    // Унарный минус – заменяем на специальный токен
                    tokens.add("u_minus");
                } else {
                    tokens.add(String.valueOf(ch));
                }
                i++;
            } else if (ch == '(' || ch == ')') {
                tokens.add(String.valueOf(ch));
                i++;
            } else {
                throw new WrongExpression("Недопустимый символ: " + ch);
            }
        }
        return tokens;
    }

    //Проверяет, является ли строка числом (содержит только цифры и точку).
    private static boolean isNumber(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    //Проверяет, является ли символ бинарным оператором.
    private static boolean isOperatorChar(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    //Проверяет, является ли строка бинарным оператором или унарным минусом.
    private static boolean isOperator(String s) {
        return s.equals("+") || s.equals("-") || s.equals("*") || s.equals("/") || s.equals("u_minus");
    }

    //Возвращает приоритет оператора (для алгоритма сортировочной станции).
    private static int getPriority(String op) {
        switch (op) {
            case "(": return PRIORITY_OPEN_BRACKET;
            case "+":
            case "-": return PRIORITY_ADD_SUB;
            case "*":
            case "/": return PRIORITY_MUL_DIV;
            case "u_minus": return PRIORITY_UNARY_MINUS;
            default: return 0;
        }
    }

    //Проверяет, является ли последний токен оператором или открывающей скобкой (нужно для определения унарного минуса).
    private static boolean isOperatorOrOpenBracket(String token) {
        return isOperator(token) || token.equals("(");
    }

    /**
    * Вычисляет значение выражения, заданного в обратной польской записи.
    * @param polishExpr строка в ОПЗ (токены разделены пробелами)
    * @return результат вычисления
    * @throws WrongExpression при недостатке операндов или делении на ноль
    */
    private static double evaluate(String polishExpr) throws WrongExpression {
        Deque<Double> stack = new ArrayDeque<>();
        String[] tokens = polishExpr.split("\\s+");

        for (String token : tokens) {
            if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (token.equals("u_minus")) {
                // Унарный минус: меняем знак верхнего элемента стека
                if (stack.isEmpty()) {
                    throw new WrongExpression("Недостаточно операндов для унарного минуса");
                }
                double a = stack.pop();
                stack.push(-a);
            } else {
                // Бинарный оператор
                if (stack.size() < 2) {
                    throw new WrongExpression("Недостаточно операндов для операции " + token);
                }
                double b = stack.pop();
                double a = stack.pop();
                double result;
                switch (token) {
                    case "+":
                        result = a + b;
                        break;
                    case "-":
                        result = a - b;
                        break;
                    case "*":
                        result = a * b;
                        break;
                    case "/":
                        if (Math.abs(b) < 1e-12) {
                            throw new WrongExpression("Деление на ноль");
                        }
                        result = a / b;
                        break;
                    default:
                        throw new WrongExpression("Неизвестная операция " + token);
                }
                stack.push(result);
            }
        }

        if (stack.size() != 1) {
            throw new WrongExpression("Некорректное выражение: в стеке осталось " + stack.size() + " элементов");
        }
        return stack.pop();
    }

    /**
    * Публичный метод вычисления выражения. Реализует интерфейс StringCalculator.
    * Выполняет преобразование в ОПЗ и последующее вычисление.
    * @param expression выражение в инфиксной форме (без пробелов)
    * @return числовой результат
    * @throws WrongExpression при любой ошибке в выражении
    */
    @Override
    public double calculate(String expression) throws WrongExpression {
        if (expression == null || expression.trim().isEmpty()) {
            throw new WrongExpression("Пустое выражение");
        }
        String polishExpr = polish(expression);
        return evaluate(polishExpr);
    }
} 