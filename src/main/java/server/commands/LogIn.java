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

public class LogIn extends CollectionCommand {
    private static final Logger log = LoggerFactory.getLogger(LogIn.class);

    public LogIn(CollectionManager c) {
        super("log_in", null, c);
    }

    @Override
    public Response execute(Request request, User user) {
        try (Connection connection = DBManager.getConnection()) {

            String getSalt = "SELECT salt FROM users WHERE login = ?";

            PreparedStatement saltStmt = connection.prepareStatement(getSalt);
            saltStmt.setString(1, user.getName());

            ResultSet saltRs = saltStmt.executeQuery();

            if (!saltRs.next()) {
                return new AuthenticationResponse("Пользователь не зарегистрирован", user);
            }

            String salt = saltRs.getString("salt");

            String inputHash = PasswordManager.hash(user.getPassword(), salt);

            String checkPassword = "SELECT * FROM users WHERE login = ? AND password = ?";
            PreparedStatement pstmt = connection.prepareStatement(checkPassword);

            pstmt.setString(1, user.getName());
            pstmt.setString(2, inputHash);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                user.setPassword(inputHash);
                user.setID(rs.getInt("id"));
                return new AuthenticationResponse(null, user);
            }
            return new AuthenticationResponse("Вы указали неверный логин или пароль", user);
        } catch (SQLException e) {
            String sqlState = e.getSQLState();
            String message = e.getMessage();

            log.error("Ошибка SQL (State: {}): {}", sqlState, message);

            return new AuthenticationResponse("База данных не доступна " + e.getMessage(), user);
        }
    }
}
