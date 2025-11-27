import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // 1. Database Configuration
    private static final String URL = "jdbc:mysql://localhost:3306/attendance_db";
    private static final String USER = "root";

    // 👇 CHANGE THIS TO YOUR ACTUAL MYSQL PASSWORD 👇
    private static final String PASSWORD = "#Mysqlpass44";

    public static Connection getConnection() {
        Connection con = null;
        try {
            // Load the Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to Database
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ SUCCESS: Connected to attendance_db!");

        } catch (ClassNotFoundException e) {
            System.out.println("❌ ERROR: Driver not found!");
        } catch (SQLException e) {
            System.out.println("❌ ERROR: Connection Failed! Check your Password.");
        }
        return con;
    }
}