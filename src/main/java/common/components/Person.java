package common.components;

import client.Runner.Runner;
import client.network.Client;
import common.exceptions.NotOriginalPassIdException;

import java.util.Objects;
import java.util.Scanner;

/**
 * Класс, представляющий некую персону.
 * Наследуется от Component.
 *
 * @author DmitryNiz
 * @see Component
 */
public class Person extends Component {
    private final String name; //Поле не может быть null, Строка не может быть пустой
    private final double height; //Значение поля должно быть больше 0
    private final Float weight; //Поле может быть null, Значение поля должно быть больше 0
    private final String passportID; //Значение этого поля должно быть уникальным, Длина строки не должна быть больше 39, Поле не может быть null
    private final Location location; //Поле не может быть null

    public Person(String name, double height, Float weight, String passportID, Location location) {
        super();
        this.name = name;
        this.height = height;
        this.weight = weight;
        this.passportID = passportID;
        this.location = location;
    }

    @Override
    public String toString() {
        return "Имя : " + name + "\n" +
                "Рост : " + height + "\n" +
                "Вес : " + weight + "\n" +
                "Данные паспорта : " + passportID + "\n" +
                "== Локация ==\n" + location.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, height, weight, passportID, location);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(name, person.name) && height == person.height &&
                Objects.equals(weight, person.weight) && Objects.equals(passportID, person.passportID)
                && Objects.equals(location, person.location);
    }

    public int getValue() {
        return (int) (name.length() + height);
    }

    public String getPassportID() {
        return passportID;
    }

    public String getName() {
        return name;
    }

    public double getHeight() {
        return height;
    }

    public Float getWeight() {
        return weight;
    }

    public Location getLocation() {
        return location;
    }

    /**
     * Строитель для создания объектов {@link Person}.
     * Обеспечивает пошаговый ввод координат через Scanner.
     *
     * @see Person
     * @see Component.Builder
     */
    public static class Builder extends Component.Builder<Person> {
        private final Client client;

        public Builder(Scanner scanner, Client client) {
            super(scanner);
            this.client = client;
        }

        /**
         * Строит объект Person, запрашивая у пользователя значения Name, Height, Weight, PassportId и Location.
         *
         * @return новый объект Person с введенными значениями.
         */
        @Override
        public Person build() {
            return new Person(askName(), askHeight(), askWeight(), askPassportId(), askLocation());
        }

        /**
         * Запрашивает у пользователя ввод имени.
         *
         * @return введенное имя.
         */
        public String askName() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите имя :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim();
                    if (scannerLine.isEmpty()) throw new NumberFormatException();
                    return scannerLine;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные! Поле не может быть null, Строка не может быть пустой.");
                }
            }
        }

        /**
         * Запрашивает у пользователя ввод роста.
         *
         * @return введенный рост.
         */
        public double askHeight() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите рост :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim().replace(',', '.');
                    double variable = Double.parseDouble(scannerLine);
                    if (scannerLine.isEmpty() || variable <= 0) throw new NumberFormatException();
                    return variable;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные! Значение поля должно быть больше 0.");
                }
            }
        }

        /**
         * Запрашивает у пользователя ввод веса.
         *
         * @return введенный вес.
         */
        public Float askWeight() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите вес :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim().replace(',', '.');
                    if (scannerLine.isEmpty()) {
                        return null;
                    }
                    Float variable = Float.parseFloat(scannerLine);
                    if (variable <= 0) throw new NumberFormatException();
                    return variable;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные! Поле может быть null, Значение поля должно быть больше 0.");
                }
            }
        }

        /**
         * Запрашивает у пользователя ввод данных паспорта.
         *
         * @return введенные данные паспорта.
         */
        public String askPassportId() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите паспортные данные :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim();
                    if (scannerLine.isEmpty() || scannerLine.length() > 39) throw new NumberFormatException();
                    return scannerLine;
                } catch (NotOriginalPassIdException e) {
                    System.out.println("Такое Id уже указывалось");
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные!" +
                            "\nЗначение этого поля должно быть уникальным, Длина строки не должна быть больше 39, Поле не может быть null.");
                }
            }
        }

        /**
         * Создает объект Location.
         *
         * @return Location.
         */
        public Location askLocation() {
            return new Location.Builder(getScanner()).build();
        }
    }
}
