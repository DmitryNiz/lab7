package common.exceptions;

/**
 * Выбрасывается если указаны неоригинальные данные паспорта.
 *
 * @author DmitryNiz
 */
public class NotOriginalPassIdException extends RuntimeException {
    public NotOriginalPassIdException() {
        super("Такой номер паспорта уже принадлежит другому человеку.");
    }
}
