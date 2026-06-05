package server.commands;

import common.requests.Request;
import common.responses.AuthenticationResponse;
import common.responses.Response;
import common.utility.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import server.database.DBManager;
import server.utility.CollectionManager;
import server.utility.PasswordManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Register extends CollectionCommand {
    private static final Logger log = LoggerFactory.getLogger(Register.class);

    public Register(CollectionManager c) {
        super("sing_up", null, c);
    }

    @Override
    public Response execute(Request request, User user) {
        try (Connection connection = DBManager.getConnection()) {

            PreparedStatement pstmt = connection.prepareStatement("INSERT INTO users (login, password, salt) VALUES (?, ?, ?) RETURNING id;");

            String salt = PasswordManager.salt();
            String hash = PasswordManager.hash(user.getPassword(), salt);

            pstmt.setString(1, user.getName());
            pstmt.setString(2, hash);
            pstmt.setString(3, salt);

            ResultSet rs = pstmt.executeQuery();

            user.setPassword(hash);
            if (rs.next()) {
                user.setID(rs.getInt("id"));
            }
            return new AuthenticationResponse(null, user);
        } catch (SQLException e) {
            String sqlState = e.getSQLState();
            String message = e.getMessage();

            log.error("Ошибка SQL (State: {}): {}", sqlState, message);

            if (e.getMessage().contains("unique")) {
                return new AuthenticationResponse("Пользователь уже существует", user);
            } else {
                return new AuthenticationResponse("База данных не доступна " + e.getMessage(), user);
            }
        }
    }
}
