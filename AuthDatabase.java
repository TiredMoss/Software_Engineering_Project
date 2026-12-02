/*import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

public class AuthDatabase {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/UserData";
    private static final String USER = "root"; 
    private static final String PASSWORD = ""; //Replace with apssword when made

    private static Connection connect() throws SQLException {
        return DriverManager.getConenction(
            URL, USER, PASSWORD);
    }

    public static boolean registerUser(String username, String email, String password){
        String sql = "INSERT INTO Users (username, email, password_hash) VALUES (?, ?, ?)";
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12));

        try (Connection conn = connect();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, hashedPassword);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())){
                System.out.println("Username or email already exists.");
            }else{
                e.printStackTrace();
            }

            return false;
        }
    }

*/