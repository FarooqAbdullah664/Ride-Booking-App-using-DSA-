import java.sql.*;
import java.util.ArrayList;
import java.util.List;

class DB {
    private static final String DB_FILE = "ridego.db";
    private static Connection conn;

    static void init() {
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE);
            Statement st = conn.createStatement();
            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "full_name TEXT NOT NULL," +
                "username TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL" +
                ")");
            st.execute("CREATE TABLE IF NOT EXISTS rides (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT NOT NULL," +
                "pickup TEXT NOT NULL," +
                "dropoff TEXT NOT NULL," +
                "fare TEXT NOT NULL," +
                "distance TEXT NOT NULL," +
                "driver TEXT NOT NULL," +
                "status TEXT NOT NULL," +
                "date TEXT NOT NULL" +
                ")");
            st.close();
        } catch (Exception e) {
            System.err.println("DB init error: " + e.getMessage());
        }
    }

    static String registerUser(String fullName, String username, String password) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (full_name, username, password) VALUES (?,?,?)");
            ps.setString(1, fullName);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.executeUpdate();
            ps.close();
            return null;
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) return "Username already exists!";
            return "Error: " + e.getMessage();
        }
    }

    static String loginUser(String username, String password) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT full_name FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            String name = rs.next() ? rs.getString("full_name") : null;
            rs.close(); ps.close();
            return name;
        } catch (Exception e) { return null; }
    }

    static void saveRide(String username, String pickup, String dropoff,
                         String fare, String distance, String driver, String status, String date) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO rides (username,pickup,dropoff,fare,distance,driver,status,date) VALUES (?,?,?,?,?,?,?,?)");
            ps.setString(1, username); ps.setString(2, pickup);
            ps.setString(3, dropoff);  ps.setString(4, fare);
            ps.setString(5, distance); ps.setString(6, driver);
            ps.setString(7, status);   ps.setString(8, date);
            ps.executeUpdate(); ps.close();
        } catch (Exception e) { System.err.println("saveRide error: " + e.getMessage()); }
    }

    static List<MainFrame.RideEntry> getRides(String username) {
        List<MainFrame.RideEntry> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT r.id, r.pickup, r.dropoff, r.fare, r.distance, r.driver, r.status, r.date, " +
                "COALESCE(u.full_name, r.username) as passenger_name " +
                "FROM rides r LEFT JOIN users u ON r.username = u.username " +
                "WHERE r.username=? ORDER BY r.id DESC");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new MainFrame.RideEntry(
                    rs.getInt("id"),
                    rs.getString("passenger_name"),
                    rs.getString("pickup"),  rs.getString("dropoff"),
                    rs.getString("fare"),    rs.getString("distance"),
                    rs.getString("driver"),  rs.getString("status"),
                    rs.getString("date")));
            }
            rs.close(); ps.close();
        } catch (Exception e) { System.err.println("getRides error: " + e.getMessage()); }
        return list;
    }
}
