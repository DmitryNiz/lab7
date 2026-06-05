package common.components;

import client.Runner.Runner;

import java.util.Objects;
import java.util.Scanner;

/**
 * Класс, представляющий некую локацию.
 * Наследуется от Component.
 *
 * @author DmitryNiz
 * @see Component
 */
public class Location extends Component {
    private final float x;
    private final Float y; //Поле не может быть null
    private final String name;//Поле может быть null

    public Location(String name, float x, Float y) {
        super();
        this.name = name;
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "Имя : " + name + "\n" +
                "Координата X : " + x + "\n" +
                "Координата Y : " + y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, x, y);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Objects.equals(name, location.name) && x == location.x && Objects.equals(y, location.y);
    }

    public String getName() {
        return name;
    }

    public float getX() {
        return x;
    }

    public Float getY() {
        return y;
    }

    /**
     * Строитель для создания объектов {@link Location}.
     * Обеспечивает пошаговый ввод координат через Scanner.
     *
     * @see Location
     * @see Component.Builder
     */
    public static class Builder extends Component.Builder<Location> {
        public Builder(Scanner scanner) {
            super(scanner);
        }

        /**
         * Строит объект Location, запрашивая у пользователя значения X, Y и Name.
         *
         * @return новый объект Location с введенными координатами и именем.
         */
        @Override
        public Location build() {
            return new Location(askName(), askX(), askY());
        }

        /**
         * Запрашивает у пользователя ввод имени.
         *
         * @return введенное имя.
         */
        public String askName() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите название локации :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim();
                    if (scannerLine.isEmpty()) {
                        return null;
                    }
                    return scannerLine;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные!");
                }
            }
        }

        /**
         * Запрашивает у пользователя ввод координаты X.
         *
         * @return введенная координата X.
         */
        public float askX() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите X координату :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim().replace(',', '.');
                    Float variable = Float.parseFloat(scannerLine);
                    return variable;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные!");
                }
            }
        }

        /**
         * Запрашивает у пользователя ввод координаты Y.
         *
         * @return введенная координата Y.
         */
        public Float askY() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите Y координату :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim().replace(',', '.');
                    if (scannerLine.isEmpty()) throw new NumberFormatException();
                    Float variable = Float.parseFloat(scannerLine);
                    return variable;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные! Поле не может быть null.");
                }
            }
        }
    }
}
