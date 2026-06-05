package common.components;

import client.Runner.Runner;
import client.network.Client;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Scanner;

/**
 * Класс, представляющий некую учебную группу.
 * Наследуется от Component.
 *
 * @author DmitryNiz
 * @see Component
 */
public class StudyGroup extends Component {
    private final LocalDateTime creationDate; //Поле не может быть null, Значение этого поля должно генерироваться автоматически
    private int id;
    private String name; //Поле не может быть null, Строка не может быть пустой
    private Coordinates coordinates; //Поле не может быть null
    private int studentsCount; //Значение поля должно быть больше 0
    private Double averageMark; //Значение поля должно быть больше 0, Поле может быть null
    private FormOfEducation formOfEducation; //Поле не может быть null
    private Semester semesterEnum; //Поле не может быть null
    private Person groupAdmin; //Поле может быть null

    private StudyGroup(String name, Coordinates coordinates, int studentsCount, Double averageMark,
                       FormOfEducation formOfEducation, Semester semesterEnum, Person groupAdmin) {
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = LocalDateTime.now();
        this.studentsCount = studentsCount;
        this.averageMark = averageMark;
        this.formOfEducation = formOfEducation;
        this.semesterEnum = semesterEnum;
        this.groupAdmin = groupAdmin;
    }

    public StudyGroup(int id, String name, Coordinates coordinates, LocalDateTime localDateTime, int studentsCount, Double averageMark,
                      FormOfEducation formOfEducation, Semester semesterEnum, Person groupAdmin) {
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = localDateTime;
        this.studentsCount = studentsCount;
        this.averageMark = averageMark;
        this.formOfEducation = formOfEducation;
        this.semesterEnum = semesterEnum;
        this.groupAdmin = groupAdmin;
    }

    @Override
    public String toString() {
        return "ID : " + id + "\n" +
                "Название группы : " + name + "\n" +
                "== Координаты ==\n" + coordinates.toString() + "\n" +
                "Дата создания : " + creationDate + "\n" +
                "Количество студентов : " + studentsCount + "\n" +
                "Средняя оценка : " + averageMark + "\n" +
                "== Админ группы ==\n" +
                (groupAdmin != null ? groupAdmin.toString() : "null") + "\n" +
                "Форма образования : " + formOfEducation + "\n" +
                "Семестр : " + semesterEnum + "\n";
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, coordinates, creationDate, studentsCount, averageMark, groupAdmin, formOfEducation, semesterEnum);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StudyGroup studyGroup = (StudyGroup) o;
        return id == studyGroup.id && Objects.equals(name, studyGroup.name) && Objects.equals(coordinates, studyGroup.coordinates)
                && Objects.equals(creationDate, studyGroup.creationDate) && studentsCount == studyGroup.studentsCount
                && Objects.equals(averageMark, studyGroup.averageMark) && Objects.equals(groupAdmin, studyGroup.groupAdmin)
                && Objects.equals(formOfEducation, studyGroup.formOfEducation) && Objects.equals(semesterEnum, studyGroup.semesterEnum);
    }

    /**
     * @return уникальный идентификатор группы
     */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return администратор группы
     */
    public Person getGroupAdmin() {
        return groupAdmin;
    }

    /**
     * @param groupAdmin новый администратор группы
     */
    public void setGroupAdmin(Person groupAdmin) {
        this.groupAdmin = groupAdmin;
    }

    /**
     * @return количество студентов в группе
     */
    public int getStudentsCount() {
        return studentsCount;
    }

    /**
     * @param studentsCount новое количество студентов
     */
    public void setStudentsCount(int studentsCount) {
        this.studentsCount = studentsCount;
    }

    public int getValue() {
        return name.length() + studentsCount;
    }

    public String getName() {
        return name;
    }

    /**
     * @param name новое название группы
     */
    public void setName(String name) {
        this.name = name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * @param coordinates новые координаты
     */
    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    public Double getAverageMark() {
        return averageMark;
    }

    /**
     * @param averageMark новый средний балл
     */
    public void setAverageMark(Double averageMark) {
        this.averageMark = averageMark;
    }

    public FormOfEducation getFormOfEducation() {
        return formOfEducation;
    }

    /**
     * @param formOfEducation новая форма обучения
     */
    public void setFormOfEducation(FormOfEducation formOfEducation) {
        this.formOfEducation = formOfEducation;
    }

    public Semester getSemesterEnum() {
        return semesterEnum;
    }

    /**
     * @param semesterEnum новый семестр
     */
    public void setSemesterEnum(Semester semesterEnum) {
        this.semesterEnum = semesterEnum;
    }

    /**
     * Строитель для создания объектов {@link StudyGroup}.
     * Обеспечивает пошаговый ввод координат через Scanner.
     *
     * @see StudyGroup
     * @see Component.Builder
     */
    public static class Builder extends Component.Builder<StudyGroup> {
        private final Client client;

        public Builder(Scanner scanner, Client client) {
            super(scanner);
            this.client = client;
        }


        /**
         * Строит объект Person, запрашивая у пользователя значения Name, Coordinates, StudentsCount,
         * AverageMark, FormOfEducation, Semester и GroupAdmin.
         *
         * @return новый объект StudyGroup с введенными значениями.
         */
        @Override
        public StudyGroup build() {
            return new StudyGroup(askName(), askCoordinates(), askStudentsCount(), askAverageMark(),
                    askFormOfEducation(), askSemester(), askGroupAdmin());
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
         * Создает объект Coordinates.
         *
         * @return Coordinates.
         */
        public Coordinates askCoordinates() {
            return new Coordinates.Builder(getScanner()).build();
        }

        /**
         * Запрашивает у пользователя ввод количества студентов.
         *
         * @return введенное количество.
         */
        public int askStudentsCount() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите количество студентов в группе :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim();
                    int variable = Integer.parseInt(scannerLine);
                    if (variable <= 0) throw new NumberFormatException();
                    return variable;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные! Значение поля должно быть больше 0.");
                }
            }
        }

        /**
         * Запрашивает у пользователя ввод среднего балла обучающихся.
         *
         * @return введенное средний балл.
         */
        public Double askAverageMark() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите средний балл обучающихся :");
                }
                try {
                    String scannerLine = getScanner().nextLine().trim().replace(',', '.');
                    if (scannerLine.isEmpty()) {
                        return null;
                    }
                    Double variable = Double.parseDouble(scannerLine);
                    if (variable <= 0) throw new NumberFormatException();
                    return variable;
                } catch (NumberFormatException e) {
                    System.out.println("Указаны не верные данные! Значение поля должно быть больше 0.");
                }
            }
        }

        /**
         * Создает объект Person.
         *
         * @return Person.
         */
        public Person askGroupAdmin() {
            while (true) {
                if (Runner.getConsoleMode()) {
                    System.out.print("Введите \"y\" если хотите ввести данные админа группы :");
                }
                String scannerLine = getScanner().nextLine().trim();
                if (scannerLine.equals("y")) {
                    return new Person.Builder(getScanner(), client).build();
                } else {
                    return null;
                }
            }
        }

        /**
         * Выбирает значение перечисления FormOfEducation.
         *
         * @return выбранное значение.
         */
        public FormOfEducation askFormOfEducation() {
            return new FormOfEducation.Builder(getScanner()).build();
        }

        /**
         * Выбирает значение перечисления Semester.
         *
         * @return выбранное значение.
         */
        public Semester askSemester() {
            return new Semester.Builder(getScanner()).build();
        }
    }
}