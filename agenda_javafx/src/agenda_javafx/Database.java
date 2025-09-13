/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package agenda_javafx;

/**
 *
 * @author Asus TUF
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private final String url;
    private final String user;
    private final String password;

    // Construir con URL completa jdbc:mariadb://host:port/db
    public Database(String url, String user, String password) {
        this.url = "jdbc:mariadb://localhost:3307/agenda";
        this.user = "alan";
        this.password = "caraban52";
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
