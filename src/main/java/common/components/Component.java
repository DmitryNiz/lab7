package common.components;

import java.io.Serializable;
import java.util.Scanner;

/**
 * Базовый компонент системы. Содержит вложенный абстрактный класс Builder
 * для реализации паттерна "Строитель" (Builder pattern).
 *
 * @author DmitryNiz
 */
public class Component implements Serializable {
    /**
     * Абстрактный класс для создания объектов типа <T>
     *
     * @param <T> тип объекта, который будет создаваться строителем
     */
    public abstract static class Builder<T> {
        private final Scanner scanner;

        public Builder(Scanner scanner) {
            this.scanner = scanner;
        }

        /**
         * Создает и возвращает объект типа T.
         *
         * @return объект типа <T>
         */
        public abstract T build();

        /**
         * Возвращает сканер, используемый для чтения входных данных.
         *
         * @return сканер для чтения данных
         */
        public Scanner getScanner() {
            return scanner;
        }
    }
}
