import java.sql.Connection;
import java.sql.DriverManager;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/bloodbank";
        String user = "root";  // Change as needed
        String password = "System";  // Change if you have a password

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            if (conn != null) {
                System.out.println("Connected to MySQL successfully!");
            }
        } catch (Exception e) {
            e.printStackTrace();
}
}
}