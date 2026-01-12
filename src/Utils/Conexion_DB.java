package Utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion_DB {

    private static final String URL =
            "jdbc:mysql://metro.proxy.rlwy.net:49314/railway?useSSL=false&serverTimezone=UTC";

    private static final String USER = "root";
    private static final String PASS = "uXLGhqXcvTUkPAgyaIJrpAnXgKWPoUrH";

    public static Connection getConexion() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.out.println("Error de conexión");
            e.printStackTrace();
            return null;
        }
    }
}


