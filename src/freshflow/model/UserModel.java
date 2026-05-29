package freshflow.model;

import freshflow.config.Config;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserModel {
    private String username;
    private String password;

    public UserModel() {}

    public UserModel(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Fungsi cek login multi-user
    public String loginCek() {
        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";
        try {
            Connection conn = Config.configDB();
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, this.username);
            pst.setString(2, this.password);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getString("role"); // Mengembalikan 'admin' atau 'pelanggan'
            }
        } catch (SQLException e) {
            System.out.println("Error Login: " + e.getMessage());
        }
        return null;
    }

    // Fungsi membuat akun pelanggan baru (Transaksi SQL aman untuk 2 tabel sekaligus)
    public boolean registerPelanggan(String nama, String telp, String alamat) {
        Connection conn = null;
        try {
            conn = Config.configDB();
            conn.setAutoCommit(false);

            String sqlUser = "INSERT INTO users (username, password, role) VALUES (?, ?, 'pelanggan')";
            PreparedStatement pstUser = conn.prepareStatement(sqlUser);
            pstUser.setString(1, this.username);
            pstUser.setString(2, this.password);
            pstUser.executeUpdate();

            String sqlPelanggan = "INSERT INTO pelanggan (username, nama_pelanggan, no_telepon, alamat) VALUES (?, ?, ?, ?)";
            PreparedStatement pstPelanggan = conn.prepareStatement(sqlPelanggan);
            pstPelanggan.setString(1, this.username);
            pstPelanggan.setString(2, nama);
            pstPelanggan.setString(3, telp);
            pstPelanggan.setString(4, alamat);
            pstPelanggan.executeUpdate();

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            System.out.println("Error Registrasi: " + e.getMessage());
            return false;
        }
    }
}