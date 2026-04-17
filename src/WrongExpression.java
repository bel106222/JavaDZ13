/*
Исключение, выбрасываемое при некорректном выражении.
Содержит сообщение об ошибке.
*/
public class WrongExpression extends Exception{
    public WrongExpression(String message) {
        super(message);
    }
}