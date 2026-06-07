package crime.reporting.system;

import java.sql.*;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/crime_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Change to your MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void createTables() {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL,
                    full_name VARCHAR(100),
                    email VARCHAR(100),
                    phone VARCHAR(20),
                    role ENUM('admin','user') DEFAULT 'user',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS crimes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    crime_type VARCHAR(100),
                    location VARCHAR(200),
                    description TEXT,
                    suspect_name VARCHAR(100),
                    reporter_name VARCHAR(100),
                    reporter_contact VARCHAR(50),
                    reported_by INT,
                    status VARCHAR(50) DEFAULT 'Pending',
                    report_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (reported_by) REFERENCES users(id)
                )
            """);

            // Insert default admin if not exists
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users WHERE role='admin'");
            rs.next();
            if (rs.getInt(1) == 0) {
                st.execute("INSERT INTO users (username, password, full_name, email, role) VALUES ('admin', 'admin123', 'System Admin', 'admin@crime.gov', 'admin')");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
