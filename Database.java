import java.sql.*;

public class Database {
    static final String URL = "jdbc:sqlite:feedback.db";
    private static Connection conn;

    public static Connection connect() throws Exception {
        if (conn == null || conn.isClosed()) {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(URL);
            Statement st = conn.createStatement();
            st.execute("PRAGMA journal_mode=WAL");
            st.execute("PRAGMA busy_timeout=5000");
            st.close();
        }
        return conn;
    }

    public static void init() throws Exception {
        Statement s = connect().createStatement();
        s.executeUpdate("CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,email TEXT UNIQUE,password TEXT,role TEXT)");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS teachers(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,department TEXT,subject TEXT,added_at DATETIME DEFAULT CURRENT_TIMESTAMP)");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS feedback(id INTEGER PRIMARY KEY AUTOINCREMENT,user_id INTEGER,teacher_id INTEGER,teacher TEXT,subject TEXT,rating INTEGER,message TEXT,submitted_at DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE(user_id,teacher_id))");
        try { s.executeUpdate("INSERT INTO users(name,email,password,role) VALUES('Admin','admin@college.edu','admin123','admin')"); } catch (Exception ignored) {}
        ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM teachers");
        if (rs.next() && rs.getInt(1) == 0) {
            s.executeUpdate("INSERT INTO teachers(name,department,subject) VALUES('Dr. Sharma','Computer Science','Data Structures'),('Prof. Rao','Mathematics','Linear Algebra'),('Dr. Mehta','Physics','Quantum Mechanics'),('Prof. Iyer','Electronics','Digital Circuits'),('Dr. Nair','Chemistry','Organic Chemistry'),('Prof. Das','Management','Business Ethics')");
        }
        rs.close(); s.close();
    }

    public static ResultSet login(String email, String pass) throws Exception {
        PreparedStatement ps = connect().prepareStatement("SELECT * FROM users WHERE email=? AND password=?");
        ps.setString(1,email); ps.setString(2,pass); return ps.executeQuery();
    }
    public static boolean emailExists(String email) throws Exception {
        PreparedStatement ps = connect().prepareStatement("SELECT id FROM users WHERE email=?");
        ps.setString(1,email); ResultSet rs=ps.executeQuery(); boolean e=rs.next(); rs.close(); ps.close(); return e;
    }
    public static void register(String name,String email,String pass,String role) throws Exception {
        PreparedStatement ps = connect().prepareStatement("INSERT INTO users(name,email,password,role) VALUES(?,?,?,?)");
        ps.setString(1,name);ps.setString(2,email);ps.setString(3,pass);ps.setString(4,role);ps.executeUpdate();ps.close();
    }
    public static ResultSet getAllTeachers() throws Exception {
        return connect().createStatement().executeQuery("SELECT * FROM teachers ORDER BY name");
    }
    public static void addTeacher(String name,String dept,String subj) throws Exception {
        PreparedStatement ps=connect().prepareStatement("INSERT INTO teachers(name,department,subject) VALUES(?,?,?)");
        ps.setString(1,name);ps.setString(2,dept);ps.setString(3,subj);ps.executeUpdate();ps.close();
    }
    public static void deleteTeacher(int id) throws Exception {
        PreparedStatement ps=connect().prepareStatement("DELETE FROM teachers WHERE id=?");
        ps.setInt(1,id);ps.executeUpdate();ps.close();
    }
    public static void submitFeedback(int userId,int teacherId,int rating,String msg) throws Exception {
        PreparedStatement gt=connect().prepareStatement("SELECT name,subject FROM teachers WHERE id=?");
        gt.setInt(1,teacherId); ResultSet t=gt.executeQuery();
        String teacher=t.next()?t.getString("name"):"Unknown";
        String subject=t.getString("subject");
        t.close(); gt.close();
        PreparedStatement ps=connect().prepareStatement("INSERT INTO feedback(user_id,teacher_id,teacher,subject,rating,message) VALUES(?,?,?,?,?,?)");
        ps.setInt(1,userId);ps.setInt(2,teacherId);ps.setString(3,teacher);ps.setString(4,subject);ps.setInt(5,rating);ps.setString(6,msg);
        ps.executeUpdate();ps.close();
    }
    public static boolean hasAlreadyReviewed(int userId,int teacherId) throws Exception {
        PreparedStatement ps=connect().prepareStatement("SELECT id FROM feedback WHERE user_id=? AND teacher_id=?");
        ps.setInt(1,userId);ps.setInt(2,teacherId);ResultSet rs=ps.executeQuery();boolean e=rs.next();rs.close();ps.close();return e;
    }
    public static ResultSet getMyFeedback(int userId) throws Exception {
        PreparedStatement ps=connect().prepareStatement("SELECT id,teacher,subject,rating,message,submitted_at FROM feedback WHERE user_id=? ORDER BY submitted_at DESC");
        ps.setInt(1,userId);return ps.executeQuery();
    }
    public static ResultSet getAllFeedback() throws Exception {
        return connect().createStatement().executeQuery("SELECT f.id,u.name as student,f.teacher,f.subject,f.rating,f.message,f.submitted_at FROM feedback f JOIN users u ON f.user_id=u.id ORDER BY f.submitted_at DESC");
    }
    public static void deleteFeedback(int id) throws Exception {
        PreparedStatement ps=connect().prepareStatement("DELETE FROM feedback WHERE id=?");
        ps.setInt(1,id);ps.executeUpdate();ps.close();
    }
    public static ResultSet getStats() throws Exception {
        return connect().createStatement().executeQuery("SELECT (SELECT COUNT(*) FROM feedback) AS total_feedback,(SELECT COUNT(*) FROM users WHERE role='student') AS total_students,(SELECT COUNT(*) FROM teachers) AS total_teachers,(SELECT IFNULL(ROUND(AVG(rating),1),0) FROM feedback) AS avg_rating");
    }
    public static ResultSet getTopTeachers() throws Exception {
        return connect().createStatement().executeQuery("SELECT teacher as name,subject,ROUND(AVG(rating),1) as avg_rating,COUNT(*) as count FROM feedback GROUP BY teacher ORDER BY avg_rating DESC LIMIT 5");
    }
    public static ResultSet getRatingDistribution() throws Exception {
        return connect().createStatement().executeQuery("SELECT rating, COUNT(*) as count FROM feedback GROUP BY rating ORDER BY rating");
    }
    public static ResultSet getMonthlyFeedback() throws Exception {
        return connect().createStatement().executeQuery("SELECT strftime('%m',submitted_at) as month, COUNT(*) as count FROM feedback GROUP BY month ORDER BY month");
    }
    public static ResultSet getAllUsers() throws Exception {
        return connect().createStatement().executeQuery("SELECT id,name,email,role,created_at FROM users ORDER BY id DESC");
    }
    public static void deleteUser(int id) throws Exception {
        PreparedStatement ps=connect().prepareStatement("DELETE FROM users WHERE id=?");
        ps.setInt(1,id);ps.executeUpdate();ps.close();
    }
}
