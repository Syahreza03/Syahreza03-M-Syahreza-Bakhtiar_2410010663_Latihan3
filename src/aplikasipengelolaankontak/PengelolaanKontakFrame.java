package aplikasipengelolaankontak;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.*;
import java.util.Vector;

public class PengelolaanKontakFrame extends JFrame {
    private JTextField tfNama, tfTelepon, tfCari;
    private JComboBox<String> cbKategori;
    private JTable table;
    private DefaultTableModel model;
    private Connection conn;

    public PengelolaanKontakFrame() {
        setTitle("Latihan 3 - Aplikasi Pengelolaan Kontak");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initDB();   // koneksi database
        initUI();   // buat tampilan
        loadData(); // tampilkan data
    }

    // ======================== DATABASE ========================
    private void initDB() {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:kontak.db");
            Statement st = conn.createStatement();
            st.execute(
                "CREATE TABLE IF NOT EXISTS kontak (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama TEXT NOT NULL, " +
                "telepon TEXT NOT NULL, " +
                "kategori TEXT NOT NULL)"
            );
            st.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal membuat database: " + e.getMessage());
        }
    }

    // ======================== UI ========================
    private void initUI() {
        Color bg = new Color(247, 249, 255);
        Font font = new Font("Segoe UI", Font.PLAIN, 13);
        getContentPane().setBackground(bg);
        setLayout(new BorderLayout(10, 10));

        // ========== PANEL CARI ==========
        JPanel cariPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        cariPanel.setBackground(bg);
        cariPanel.add(new JLabel("Cari:"));
        tfCari = new JTextField(20);
        JButton btnCari = new JButton("Cari");
        cariPanel.add(tfCari);
        cariPanel.add(btnCari);

        // ========== PANEL INPUT ==========
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Data Kontak"));
        inputPanel.setBackground(bg);

        inputPanel.add(new JLabel("Nama:"));
        tfNama = new JTextField();
        inputPanel.add(tfNama);

        inputPanel.add(new JLabel("Nomor Telepon:"));
        tfTelepon = new JTextField();
        inputPanel.add(tfTelepon);

        inputPanel.add(new JLabel("Kategori:"));
        cbKategori = new JComboBox<>(new String[]{"Keluarga", "Teman", "Kerja"});
        inputPanel.add(cbKategori);

        // ========== PANEL TOMBOL ==========
        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        tombolPanel.setBackground(bg);
        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");
        JButton btnEkspor = new JButton("Ekspor CSV");
        JButton btnImpor = new JButton("Impor CSV");
        tombolPanel.add(btnTambah);
        tombolPanel.add(btnEdit);
        tombolPanel.add(btnHapus);
        tombolPanel.add(btnEkspor);
        tombolPanel.add(btnImpor);

        // ========== PANEL INPUT + TOMBOL ==========
        JPanel atasPanel = new JPanel(new BorderLayout());
        atasPanel.setBackground(bg);
        atasPanel.add(inputPanel, BorderLayout.CENTER);
        atasPanel.add(tombolPanel, BorderLayout.SOUTH);

        // ========== TABEL ==========
        String[] kolom = {"ID", "Nama", "Telepon", "Kategori"};
        model = new DefaultTableModel(kolom, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);

        // ========== LABEL IDENTITAS ==========
        JLabel lblIdentitas = new JLabel("M. Syahreza Bakhtiar - 2410010663", SwingConstants.CENTER);
        lblIdentitas.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblIdentitas.setForeground(Color.BLUE);

        // ========== SUSUN KE FRAME ==========
        add(cariPanel, BorderLayout.NORTH);
        add(atasPanel, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);
        add(lblIdentitas, BorderLayout.SOUTH);

        // ========== EVENT HANDLER ==========
        btnTambah.addActionListener(e -> tambahKontak());
        btnEdit.addActionListener(e -> editKontak());
        btnHapus.addActionListener(e -> hapusKontak());
        btnCari.addActionListener(e -> cariKontak());
        btnEkspor.addActionListener(e -> eksporCSV());
        btnImpor.addActionListener(e -> imporCSV());

        // Klik baris tabel untuk edit
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    tfNama.setText(model.getValueAt(row, 1).toString());
                    tfTelepon.setText(model.getValueAt(row, 2).toString());
                    cbKategori.setSelectedItem(model.getValueAt(row, 3).toString());
                }
            }
        });
    }

    // ======================== CRUD ========================
    private void tambahKontak() {
        String nama = tfNama.getText().trim();
        String telepon = tfTelepon.getText().trim();
        String kategori = cbKategori.getSelectedItem().toString();

        if (nama.isEmpty() || telepon.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan Nomor Telepon tidak boleh kosong!");
            return;
        }
        if (!telepon.matches("\\d{8,15}")) {
            JOptionPane.showMessageDialog(this, "Nomor telepon harus angka (8–15 digit)");
            return;
        }

        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO kontak (nama, telepon, kategori) VALUES (?,?,?)");
            ps.setString(1, nama);
            ps.setString(2, telepon);
            ps.setString(3, kategori);
            ps.executeUpdate();
            ps.close();
            loadData();
            JOptionPane.showMessageDialog(this, "Kontak berhasil ditambahkan!");
            clearForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menambah kontak: " + e.getMessage());
        }
    }

    private void editKontak() {
        int baris = table.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kontak yang akan diedit!");
            return;
        }

        int id = (int) model.getValueAt(baris, 0);
        String nama = tfNama.getText().trim();
        String telepon = tfTelepon.getText().trim();
        String kategori = cbKategori.getSelectedItem().toString();

        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE kontak SET nama=?, telepon=?, kategori=? WHERE id=?");
            ps.setString(1, nama);
            ps.setString(2, telepon);
            ps.setString(3, kategori);
            ps.setInt(4, id);
            ps.executeUpdate();
            ps.close();
            loadData();
            JOptionPane.showMessageDialog(this, "Kontak berhasil diperbarui!");
            clearForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengedit: " + e.getMessage());
        }
    }

    private void hapusKontak() {
        int baris = table.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kontak yang akan dihapus!");
            return;
        }

        int id = (int) model.getValueAt(baris, 0);
        int konfirmasi = JOptionPane.showConfirmDialog(this, 
            "Yakin ingin menghapus kontak ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM kontak WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();
            loadData();
            JOptionPane.showMessageDialog(this, "Kontak berhasil dihapus!");
            clearForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM kontak ORDER BY nama ASC");
            while (rs.next()) {
                Vector<Object> v = new Vector<>();
                v.add(rs.getInt("id"));
                v.add(rs.getString("nama"));
                v.add(rs.getString("telepon"));
                v.add(rs.getString("kategori"));
                model.addRow(v);
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage());
        }
    }

    private void cariKontak() {
        String keyword = tfCari.getText().trim();
        try {
            model.setRowCount(0);
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM kontak WHERE nama LIKE ? OR telepon LIKE ?");
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vector<Object> v = new Vector<>();
                v.add(rs.getInt("id"));
                v.add(rs.getString("nama"));
                v.add(rs.getString("telepon"));
                v.add(rs.getString("kategori"));
                model.addRow(v);
            }
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencari: " + e.getMessage());
        }
    }

    private void eksporCSV() {
        try (PrintWriter pw = new PrintWriter(new File("kontak_export.csv"))) {
            pw.println("ID,Nama,Telepon,Kategori");
            for (int i = 0; i < model.getRowCount(); i++) {
                pw.println(model.getValueAt(i, 0) + "," +
                           model.getValueAt(i, 1) + "," +
                           model.getValueAt(i, 2) + "," +
                           model.getValueAt(i, 3));
            }
            JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke kontak_export.csv");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor: " + e.getMessage());
        }
    }

    private void imporCSV() {
        try (BufferedReader br = new BufferedReader(new FileReader("kontak_export.csv"))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO kontak (nama, telepon, kategori) VALUES (?,?,?)");
                ps.setString(1, data[1]);
                ps.setString(2, data[2]);
                ps.setString(3, data[3]);
                ps.executeUpdate();
                ps.close();
            }
            loadData();
            JOptionPane.showMessageDialog(this, "Data berhasil diimpor dari CSV!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal impor: " + e.getMessage());
        }
    }

    private void clearForm() {
        tfNama.setText("");
        tfTelepon.setText("");
        cbKategori.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PengelolaanKontakFrame().setVisible(true));
    }
}
