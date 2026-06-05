package common.components;

import client.Runner.Runner;

import java.util.Scanner;

/**
 * Возможные семестры обучения.
 *
 * @author DmitryNiz
 */
public enum Semester {
    SECOND,
    FOURTH,
    SIXTH;

    /**
     * Строитель для создания объектов {@link Semester}.
     *
     * @see Semester
     * @see Component.Builder
     */
    public static class Builder extends Component.Builder<Semester> {
        public Builder(Scanner scanner) {
            super(scanner);
        }

        /**
         * Запрашивает у пользователя ввод формы обучения и преобразует
         * введенную строку в соответствующий элемент перечисления.
         *
         * @return выбранный семестр.
         */
        @Override
        public Semester build() {
            while (true) {
                if (getScanner() == Runner.getScanner()) {
                    System.out.print("варианты ввода : second, fourth, sixth.\nВведите семестр :");
                }
                try {
                    return valueOf(getScanner().nextLine().trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("Нет такого варианта ввода!");
                }
            }
        }
    }
}
