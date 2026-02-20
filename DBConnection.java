package QuizSystem;

import java.sql.*;

public class DBConnection {

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/quiz_system",
                "root",
                "@Deepika2005");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
