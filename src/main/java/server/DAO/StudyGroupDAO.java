package server.DAO;

import common.components.*;
import common.utility.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import server.database.DBManager;
import server.utility.CollectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class StudyGroupDAO {
    private static final Logger log = LoggerFactory.getLogger(StudyGroupDAO.class);
    private final CollectionManager collectionManager;
    private final DBManager dbManager = DBManager.getInstance();

    public StudyGroupDAO(CollectionManager cm) {
        this.collectionManager = cm;
    }

    public static synchronized Set<StudyGroup> loadCollection() {
        String load = """
                SELECT
                    g.id AS group_id, g.name AS group_name, g.coordinates_x, g.coordinates_y,
                    g.average_mark, g.students_count, g.creationDate, g.semester, g.form_of_education,
                    p.id AS person_id, p.name AS person_name, p.height, p.weight, p.passId,
                    p.loc_name, p.loc_x, p.loc_y
                FROM groups g
                LEFT JOIN person p ON p.id = g.person_id;
                """;

        Set<StudyGroup> set = new LinkedHashSet<>();

        try (Connection connection = DBManager.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(load);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Person person = null;
                long personId = rs.getLong("person_id");

                if (!rs.wasNull()) {
                    person = new Person(
                            rs.getString("person_name"),
                            rs.getDouble("height"),
                            rs.getFloat("weight"),
                            rs.getString("passId"),
                            new Location(
                                    rs.getString("loc_name"),
                                    rs.getFloat("loc_x"),
                                    rs.getFloat("loc_y")
                            )
                    );
                }

                StudyGroup studyGroup = new StudyGroup(
                        rs.getInt("group_id"),
                        rs.getString("group_name"),
                        new Coordinates(rs.getFloat("coordinates_x"), rs.getInt("coordinates_y")),
                        rs.getTimestamp("creationDate").toLocalDateTime(),
                        rs.getInt("students_count"),
                        rs.getDouble("average_mark"),
                        FormOfEducation.valueOf(rs.getString("form_of_education")),
                        Semester.valueOf(rs.getString("semester")),
                        person
                );
                set.add(studyGroup);
            }
            return set;

        } catch (SQLException e) {
            log.error(e.getMessage());
            return new LinkedHashSet<>();
        }
    }

    public synchronized StudyGroup addStudyGroupInDBFull(StudyGroup studyGroup, User user) {
        try (Connection connection = DBManager.getConnection()) {

            String addGroup = """
                    INSERT INTO groups (name, coordinates_x, coordinates_y, average_mark, students_count, semester, form_of_education,
                    person_id, author_id)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    RETURNING id, name, coordinates_x, coordinates_y, average_mark, students_count, creationDate, semester, form_of_education,
                    person_id, author_id;
                    """;

            String addPerson = """
                    INSERT INTO person (name, height, weight, passId, loc_name, loc_x, loc_y)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    RETURNING id, name, height, weight, passId, loc_name, loc_x, loc_y
                    """;

            connection.setAutoCommit(false);

            Person person = null;
            Long personId = null;

            if (studyGroup.getGroupAdmin() != null) {
                try (PreparedStatement pstmtPerson = connection.prepareStatement(addPerson)) {
                    pstmtPerson.setString(1, studyGroup.getGroupAdmin().getName());
                    pstmtPerson.setDouble(2, studyGroup.getGroupAdmin().getHeight());
                    pstmtPerson.setFloat(3, studyGroup.getGroupAdmin().getWeight());
                    pstmtPerson.setString(4, studyGroup.getGroupAdmin().getPassportID());

                    if (studyGroup.getGroupAdmin().getLocation() != null) {
                        pstmtPerson.setString(5, studyGroup.getGroupAdmin().getLocation().getName());
                        pstmtPerson.setFloat(6, studyGroup.getGroupAdmin().getLocation().getX());
                        pstmtPerson.setFloat(7, studyGroup.getGroupAdmin().getLocation().getY());
                    } else {
                        pstmtPerson.setNull(5, Types.VARCHAR);
                        pstmtPerson.setNull(6, Types.FLOAT);
                        pstmtPerson.setNull(7, Types.INTEGER);
                    }

                    try (ResultSet rsPerson = pstmtPerson.executeQuery()) {
                        if (rsPerson.next()) {
                            personId = rsPerson.getLong("id");
                            person = new Person(
                                    rsPerson.getString("name"),
                                    rsPerson.getDouble("height"),
                                    rsPerson.getFloat("weight"),
                                    rsPerson.getString("passId"),
                                    new Location(
                                            rsPerson.getString("loc_name"),
                                            rsPerson.getFloat("loc_x"),
                                            rsPerson.getFloat("loc_y")
                                    )
                            );
                        }
                    }
                }
            }


            try (PreparedStatement pstmtGroup = connection.prepareStatement(addGroup)) {
                pstmtGroup.setString(1, studyGroup.getName());
                pstmtGroup.setFloat(2, studyGroup.getCoordinates().getX());
                pstmtGroup.setInt(3, studyGroup.getCoordinates().getY());
                pstmtGroup.setDouble(4, studyGroup.getAverageMark());
                pstmtGroup.setInt(5, studyGroup.getStudentsCount());
                pstmtGroup.setString(6, studyGroup.getSemesterEnum().toString());
                pstmtGroup.setString(7, studyGroup.getFormOfEducation().toString());

                if (personId != null) {
                    pstmtGroup.setLong(8, personId);
                } else {
                    pstmtGroup.setNull(8, Types.INTEGER);
                }
                pstmtGroup.setInt(9, user.getID());

                try (ResultSet rsGroup = pstmtGroup.executeQuery()) {
                    if (rsGroup.next()) {
                        int id = rsGroup.getInt("id");
                        Timestamp creationDate = rsGroup.getTimestamp("creationDate");

                        connection.commit();

                        return new StudyGroup(
                                id,
                                rsGroup.getString("name"),
                                new Coordinates(rsGroup.getFloat("coordinates_x"), rsGroup.getInt("coordinates_y")),
                                creationDate.toLocalDateTime(),
                                rsGroup.getInt("students_count"),
                                rsGroup.getDouble("average_mark"),
                                FormOfEducation.valueOf(rsGroup.getString("form_of_education")),
                                Semester.valueOf(rsGroup.getString("semester")),
                                person
                        );
                    }
                }
            }


            connection.rollback();
            return null;

        } catch (SQLException e) {

            String sqlState = e.getSQLState();
            String message = e.getMessage();

            log.error("Ошибка SQL (State: {}): {}", sqlState, message);

            return null;
        }
    }

    public synchronized StudyGroup updateStudyGroupInDBFull(int id, StudyGroup studyGroup, User user) {
        String updateGroup = """
                UPDATE groups SET
                    name = ?, coordinates_x = ?, coordinates_y = ?,
                    average_mark = ?, students_count = ?, semester = ?, form_of_education = ?, person_id = ?
                WHERE id = ? AND author_id = ?
                RETURNING id, name, coordinates_x, coordinates_y, average_mark, students_count,
                          creationDate, semester, form_of_education, person_id, author_id;
                """;

        String updatePerson = """
                UPDATE person SET
                    name = ?, height = ?, weight = ?, passId = ?, loc_name = ?, loc_x = ?, loc_y = ?
                WHERE id = ?
                RETURNING id, name, height, weight, passId, loc_name, loc_x, loc_y;
                """;

        String addPerson = """
                INSERT INTO person (name, height, weight, passId, loc_name, loc_x, loc_y)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id;
                """;

        String getOldPersonId = "SELECT person_id FROM groups WHERE id = ? AND author_id = ?;";

        String deletePerson = "DELETE FROM person WHERE id = ?;";

        try (Connection connection = DBManager.getConnection()) {
            connection.setAutoCommit(false);

            Long currentPersonId = null;
            Long personIdToDelete = null;

            try (PreparedStatement pstmtCheck = connection.prepareStatement(getOldPersonId)) {
                pstmtCheck.setInt(1, id);
                pstmtCheck.setInt(2, user.getID());
                try (ResultSet rsCheck = pstmtCheck.executeQuery()) {
                    if (rsCheck.next()) {
                        long pId = rsCheck.getLong("person_id");
                        if (!rsCheck.wasNull()) {
                            currentPersonId = pId;
                        }
                    } else {
                        connection.rollback();
                        return null;
                    }
                }
            }

            Person finalPerson = null;

            if (studyGroup.getGroupAdmin() != null) {
                if (currentPersonId != null) {
                    try (PreparedStatement pstmtPerson = connection.prepareStatement(updatePerson)) {
                        pstmtPerson.setString(1, studyGroup.getGroupAdmin().getName());
                        pstmtPerson.setDouble(2, studyGroup.getGroupAdmin().getHeight());
                        pstmtPerson.setFloat(3, studyGroup.getGroupAdmin().getWeight());
                        pstmtPerson.setString(4, studyGroup.getGroupAdmin().getPassportID());
                        pstmtPerson.setString(5, studyGroup.getGroupAdmin().getLocation().getName());
                        pstmtPerson.setFloat(6, studyGroup.getGroupAdmin().getLocation().getX());
                        pstmtPerson.setFloat(7, studyGroup.getGroupAdmin().getLocation().getY());
                        pstmtPerson.setLong(8, currentPersonId);

                        try (ResultSet rsPerson = pstmtPerson.executeQuery()) {
                            if (rsPerson.next()) {
                                finalPerson = new Person(
                                        rsPerson.getString("name"),
                                        rsPerson.getDouble("height"),
                                        rsPerson.getFloat("weight"),
                                        rsPerson.getString("passId"),
                                        new Location(rsPerson.getString("loc_name"), rsPerson.getFloat("loc_x"), rsPerson.getFloat("loc_y"))
                                );
                            }
                        }
                    }
                } else {

                    try (PreparedStatement pstmtPerson = connection.prepareStatement(addPerson)) {
                        pstmtPerson.setString(1, studyGroup.getGroupAdmin().getName());
                        pstmtPerson.setDouble(2, studyGroup.getGroupAdmin().getHeight());
                        pstmtPerson.setFloat(3, studyGroup.getGroupAdmin().getWeight());
                        pstmtPerson.setString(4, studyGroup.getGroupAdmin().getPassportID());
                        pstmtPerson.setString(5, studyGroup.getGroupAdmin().getLocation().getName());
                        pstmtPerson.setFloat(6, studyGroup.getGroupAdmin().getLocation().getX());
                        pstmtPerson.setFloat(7, studyGroup.getGroupAdmin().getLocation().getY());

                        try (ResultSet rsPerson = pstmtPerson.executeQuery()) {
                            if (rsPerson.next()) {
                                currentPersonId = rsPerson.getLong("id");
                                finalPerson = studyGroup.getGroupAdmin();
                            }
                        }
                    }
                }
            } else {
                personIdToDelete = currentPersonId;
                currentPersonId = null;
            }

            StudyGroup updatedGroup = null;
            try (PreparedStatement pstmtGroup = connection.prepareStatement(updateGroup)) {
                pstmtGroup.setString(1, studyGroup.getName());
                pstmtGroup.setFloat(2, studyGroup.getCoordinates().getX());
                pstmtGroup.setInt(3, studyGroup.getCoordinates().getY());
                pstmtGroup.setDouble(4, studyGroup.getAverageMark());
                pstmtGroup.setInt(5, studyGroup.getStudentsCount());
                pstmtGroup.setString(6, studyGroup.getSemesterEnum().toString());
                pstmtGroup.setString(7, studyGroup.getFormOfEducation().toString());
                if (currentPersonId != null) {
                    pstmtGroup.setLong(8, currentPersonId);
                } else {
                    pstmtGroup.setNull(8, Types.INTEGER);
                }
                pstmtGroup.setInt(9, id);
                pstmtGroup.setInt(10, user.getID());

                try (ResultSet rsGroup = pstmtGroup.executeQuery()) {
                    if (rsGroup.next()) {
                        Timestamp creationDate = rsGroup.getTimestamp("creationDate");


                        connection.commit();

                        updatedGroup = new StudyGroup(
                                rsGroup.getInt("id"),
                                rsGroup.getString("name"),
                                new Coordinates(rsGroup.getFloat("coordinates_x"), rsGroup.getInt("coordinates_y")),
                                creationDate.toLocalDateTime(),
                                rsGroup.getInt("students_count"),
                                rsGroup.getDouble("average_mark"),
                                FormOfEducation.valueOf(rsGroup.getString("form_of_education")),
                                Semester.valueOf(rsGroup.getString("semester")),
                                finalPerson
                        );
                    }
                }
            }

            if (updatedGroup != null && personIdToDelete != null) {
                try (PreparedStatement pstmtDelete = connection.prepareStatement(deletePerson)) {
                    pstmtDelete.setLong(1, personIdToDelete);
                    pstmtDelete.executeUpdate();
                }
            }

            if (updatedGroup != null) {
                connection.commit();
                return updatedGroup;
            } else {
                log.warn("update не удался: группа не обновлена");
                connection.rollback();
                return null;
            }

        } catch (SQLException e) {
            String sqlState = e.getSQLState();
            String message = e.getMessage();

            log.error("Ошибка SQL (State: {}): {}", sqlState, message);
            return null;
        }
    }

    public synchronized int deleteGroupInDB(int id, User user) throws SQLException {
        try (Connection connection = DBManager.getConnection()) {
            String deleteRoute = "DELETE FROM groups WHERE id = ? AND author_id = ? RETURNING id;";

            PreparedStatement pstmt = connection.prepareStatement(deleteRoute);

            pstmt.setInt(1, id);
            pstmt.setInt(2, user.getID());

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }
            return -1;
        } catch (SQLException e) {
            String sqlState = e.getSQLState();
            String message = e.getMessage();

            log.error("Ошибка SQL (State: {}): {}", sqlState, message);

            return -1;
        }
    }

    public synchronized List<Integer> clearGroupsInDB(User user) throws SQLException {
        String clearCollection = "DELETE FROM groups WHERE author_id = ? RETURNING id;";
        List<Integer> list = new ArrayList<>();
        try (Connection connection = DBManager.getConnection()) {

            PreparedStatement pstmt = connection.prepareStatement(clearCollection);

            pstmt.setInt(1, user.getID());

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                    list.add(rs.getInt("id"));
            }

            return list;
        } catch (SQLException e) {

            String sqlState = e.getSQLState();
            String message = e.getMessage();
            log.error("Ошибка SQL (State: {}): {}", sqlState, message);

            return null;
        }
    }
}
