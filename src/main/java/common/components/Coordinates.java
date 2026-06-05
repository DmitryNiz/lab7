package common.components;


import client.Runner.Runner;

import java.util.Objects;
import java.util.Scanner;

/**
 * Класс, представляющий координаты в двумерном пространстве.
 * Наследуется от Component.
 *
 * @author DmitryNiz
 * @see Component
 */
public class Coordinates extends Component {
    private final Float x; //Значение поля должно быть больше -893, Поле не может быть null
    private final int y;

    public Coordinates(Float x, int y) {
        super();
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "Координата X : " + x + "\n" +
                "Координата Y : " + y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coordinates coordinates = (Coordinates) o;
        return Objects.equals(x, coordinates.x) && Objects.equals(y, coordinates.y);
    }

    public Float getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /**
     * Строитель для создания объектов {@link Coordinates}.
     * Обеспечивает пошаговый ввод координат через Scanner.
     *
     * @see Coordinates
     * @see Component.Builder
     */
    public static class Builder extends Component.Builder<Coordinates> {
        public Builder(Scanner scanner) {
            super(scanner);
        }

        /**
         * Строит объект Coordinates, запрашивая у пользователя значения X и Y.
         *
         * @return новый объект Coordinates с введенными координатами
         */
        @Override
        public Coordinates build() {
            return new Coordinates(askX(), askY());
        }

        /**
         * Запрашивает у пользователя ввод координаты X.
         *
         * @return введенная координата X.
         */
        public Float askX() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите X координату :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim().replace(',', '.');
                    Float variable = Float.parseFloat(scannerLine);
                    if (scannerLine.isEmpty() || variable <= -893) throw new NumberFormatException();
                    return variable;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны неверные данные! Значение поля должно быть больше -893, Поле не может быть null.");
                }
            }
        }

        /**
         * Запрашивает у пользователя ввод координаты Y.
         *
         * @return введенная координата Y.
         */
        public int askY() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите Y координату :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim();
                    int variable = Integer.parseInt(scannerLine);
                    if (scannerLine.isEmpty()) throw new NumberFormatException();
                    return variable;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны неверные данные!");
                }
            }
        }
    }
}
