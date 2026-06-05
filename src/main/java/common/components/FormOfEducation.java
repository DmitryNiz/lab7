package common.components;

import client.Runner.Runner;

import java.util.Scanner;

/**
 * Возможные формы обучения.
 *
 * @author DmitryNiz
 */
public enum FormOfEducation {
    DISTANCE_EDUCATION,
    FULL_TIME_EDUCATION,
    EVENING_CLASSES;

    /**
     * Строитель для создания объектов {@link FormOfEducation}.
     *
     * @see FormOfEducation
     * @see Component.Builder
     */
    public static class Builder extends Component.Builder<FormOfEducation> {
        public Builder(Scanner scanner) {
            super(scanner);
        }

        /**
         * Запрашивает у пользователя ввод формы обучения и преобразует
         * введенную строку в соответствующий элемент перечисления.
         *
         * @return выбранная форма обучения.
         */
        @Override
        public FormOfEducation build() {
            while (true) {
                if (getScanner() == Runner.getScanner()) {
                    System.out.print("Варианты ввода : distance_education, full_time_education, evening_classes.\n" +
                            "Введите форму обучения :");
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
