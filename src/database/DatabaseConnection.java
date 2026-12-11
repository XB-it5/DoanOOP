package database;

import java.sql.*;
import java.util.*;

public class DatabaseConnection {
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=diemthi;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "diemthi_app"; // đổi theo tài khoản SQL Server của bạn
    private static final String PASS = "123456"; // đổi theo mật khẩu SQL Server của bạn

    // Quy định cách đổi một dòng dữ liệu thành đối tượng
    public interface Mapper<T> {
        T map(ResultSet r) throws SQLException;
    }

    // Gắn các tham số vào dấu ? trong câu SQL
    private static PreparedStatement chuanBi(Connection c, String sql, Object[] p)
            throws SQLException {
        PreparedStatement s = c.prepareStatement(sql);
        for (int i = 0; i < p.length; i++) {
            s.setObject(i + 1, p[i]);
        }
        return s;
    }

    // Dùng cho SELECT
    public static <T> List<T> query(String sql, Mapper<T> m, Object... p) {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement s = chuanBi(c, sql, p);
             ResultSet r = s.executeQuery()) {
            List<T> ds = new ArrayList<>();
            while (r.next()) {
                ds.add(m.map(r));
            }
            return ds;
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi CSDL: " + e.getMessage(), e);
        }
    }

    // Dùng cho INSERT, UPDATE, DELETE
    public static void update(String sql, Object... p) {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement s = chuanBi(c, sql, p)) {
            s.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi CSDL: " + e.getMessage(), e);
        }
    }
}