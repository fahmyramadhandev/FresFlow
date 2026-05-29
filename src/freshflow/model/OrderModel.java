package freshflow.model;

import freshflow.config.Config;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderModel {
    private String idOrder;
    private int idPelanggan;
    private String metodePengiriman;
    private double totalBayar;

    public OrderModel() {}

    public OrderModel(String idOrder, int idPelanggan, String metodePengiriman) {
        this.idOrder = idOrder;
        this.idPelanggan = idPelanggan;
        this.metodePengiriman = metodePengiriman;
    }

    // Fungsi bagi Pelanggan untuk memesan jasa laundry
    public boolean buatOrder(String idLayanan, double berat, double hargaPerKg) {
        Connection conn = null;
        try {
            conn = Config.configDB();
            conn.setAutoCommit(false);

            // Penerapan aturan bisnis UTS: Diskon otomatis 10% jika berat >= 5 kg
            double subtotal = hargaPerKg * berat;
            if (berat >= 5.0) {
                subtotal = subtotal * 0.90; 
            }
            this.totalBayar = subtotal;

            String sqlOrder = "INSERT INTO order_laundry (id_order, id_pelanggan, metode_pengiriman, status_cucian, total_bayar) VALUES (?, ?, ?, 'Antrean', ?)";
            PreparedStatement pstOrder = conn.prepareStatement(sqlOrder);
            pstOrder.setString(1, this.idOrder);
            pstOrder.setInt(2, this.idPelanggan);
            pstOrder.setString(3, this.metodePengiriman);
            pstOrder.setDouble(4, this.totalBayar);
            pstOrder.executeUpdate();

            String sqlDetil = "INSERT INTO detil_order (id_order, id_layanan, berat_kg, subtotal) VALUES (?, ?, ?, ?)";
            PreparedStatement pstDetil = conn.prepareStatement(sqlDetil);
            pstDetil.setString(1, this.idOrder);
            pstDetil.setString(2, idLayanan);
            pstDetil.setDouble(3, berat);
            pstDetil.setDouble(4, subtotal);
            pstDetil.executeUpdate();

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            System.out.println("Gagal Membuat Transaksi: " + e.getMessage());
            return false;
        }
    }

    // Fungsi manajemen update status cucian khusus hak akses ADMIN
    public boolean updateStatusByAdmin(String idOrder, String statusBaru) {
        String sql = "UPDATE order_laundry SET status_cucian = ? WHERE id_order = ?";
        try {
            Connection conn = Config.configDB();
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, statusBaru);
            pst.setString(2, idOrder);
            pst.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Gagal update status: " + e.getMessage());
            return false;
        }
    }

    // Mengambil id_pelanggan berdasarkan username session yang sedang login
    public int dapatkanIdPelanggan(String username) {
        String sql = "SELECT id_pelanggan FROM pelanggan WHERE username = ?";
        try {
            Connection conn = Config.configDB();
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) { return rs.getInt("id_pelanggan"); }
        } catch (SQLException e) {}
        return 0;
    }
}