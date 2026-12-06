
package tms;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/tax_management";

    private static final String USER = "postgres";

    // Replace this with your PostgreSQL password
    private static final String PASSWORD = "1234";

    public static Connection getConnection() {

        try {
            Connection connection = DriverManager.getConnection(
                    URL, USER, PASSWORD
            );

            System.out.println("Database connected successfully!");

            return connection;

        } catch (SQLException e) {

    System.out.println("Database connection failed!");

    e.printStackTrace();

    return null;
        }
    }
}

