public interface StringCalculator {
    /**
     * Вычисляет значение переданного выражения.
     * @param expression строка с арифметическим выражением (без пробелов)
     * @return результат вычисления
     * @throws WrongExpression если выражение синтаксически неверно или происходит деление на ноль
     */
    double calculate(String expression) throws WrongExpression;
}