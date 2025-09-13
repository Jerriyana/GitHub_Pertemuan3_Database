package pertemuan3;

import java.util.ArrayList;
import java.util.Map;

import javax.swing.JOptionPane;

public class SistemInformasiAkademik {
    static ArrayList<Jurusan> jurusanList = new ArrayList<>();
    static ArrayList<MataKuliah> mataKuliahList = new ArrayList<>();
    static ArrayList<Mahasiswa> mahasiswaList = new ArrayList<>();

    // a. Jurusan
    static void inputJurusanBaru() {
        String kode = JOptionPane.showInputDialog("Kode Jurusan:");
        if (kode == null) return;
        String nama = JOptionPane.showInputDialog("Nama Jurusan:");
        if (nama == null) return;
        jurusanList.add(new Jurusan(kode, nama));
        // Insert ke database
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO jurusan (kode, nama) VALUES (?, ?) ON CONFLICT (kode) DO NOTHING")) {
            stmt.setString(1, kode);
            stmt.setString(2, nama);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal simpan ke database: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, "Jurusan berhasil ditambahkan.");
    }

    static void lihatDaftarJurusan() {
        StringBuilder sb = new StringBuilder("Daftar Jurusan:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT kode, nama FROM jurusan ORDER BY kode")) {
            while (rs.next()) {
                sb.append(rs.getString("kode")).append(" - ")
                  .append(rs.getString("nama")).append("\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load jurusan dari database: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    static void hapusJurusan() {
        StringBuilder sb = new StringBuilder("Daftar Jurusan:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT kode, nama FROM jurusan ORDER BY kode")) {
            while (rs.next()) {
                sb.append(rs.getString("kode")).append(" - ")
                  .append(rs.getString("nama")).append("\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load jurusan dari database: " + e.getMessage());
        }
        String kode = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan kode jurusan yang akan dihapus:");
        if (kode == null) return;
        jurusanList.removeIf(j -> j.kode.equals(kode));
        // Hapus mahasiswa yang jurusannya ini
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM mahasiswa WHERE kode_jurusan = ?")) {
            stmt.setString(1, kode);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus mahasiswa terkait jurusan: " + e.getMessage());
        }
        // Hapus relasi di jurusan_matakuliah
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM jurusan_matakuliah WHERE kode_jurusan = ?")) {
            stmt.setString(1, kode);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus relasi jurusan-matakuliah: " + e.getMessage());
        }
        // Hapus jurusan di database
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM jurusan WHERE kode = ?")) {
            stmt.setString(1, kode);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus jurusan di database: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, "Jurusan berhasil dihapus.");
    }

    // b. MataKuliah
    static void inputMataKuliahBaru() {
        // Tampilkan daftar matakuliah sebelum input
        StringBuilder sb = new StringBuilder("Daftar Mata Kuliah yang sudah ada:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT kode, nama, sks FROM matakuliah ORDER BY kode")) {
            while (rs.next()) {
                sb.append(rs.getString("kode")).append(" - ")
                  .append(rs.getString("nama")).append(" (")
                  .append(rs.getInt("sks")).append(" SKS)\n");
            }
        } catch (Exception e) {
            // ignore
        }
        JOptionPane.showMessageDialog(null, sb.toString());
        String kode = JOptionPane.showInputDialog("Kode MK:");
        if (kode == null) return;
        String nama = JOptionPane.showInputDialog("Nama MK:");
        if (nama == null) return;
        String sksStr = JOptionPane.showInputDialog("SKS:");
        if (sksStr == null) return;
        int sks = Integer.parseInt(sksStr);
        mataKuliahList.add(new MataKuliah(kode, nama, sks));
        // Insert ke database
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO matakuliah (kode, nama, sks) VALUES (?, ?, ?) ON CONFLICT (kode) DO NOTHING")) {
            stmt.setString(1, kode);
            stmt.setString(2, nama);
            stmt.setInt(3, sks);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal simpan ke database: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, "Mata Kuliah berhasil ditambahkan.");
    }

    static void hapusMataKuliah() {
        StringBuilder sb = new StringBuilder("Daftar Mata Kuliah:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT kode, nama, sks FROM matakuliah ORDER BY kode")) {
            while (rs.next()) {
                sb.append(rs.getString("kode")).append(" - ")
                  .append(rs.getString("nama")).append(" (")
                  .append(rs.getInt("sks")).append(" SKS)\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load matakuliah dari database: " + e.getMessage());
        }
        String kode = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan kode MK yang akan dihapus:");
        if (kode == null) return;
        mataKuliahList.removeIf(mk -> mk.kode.equals(kode));
        // Hapus nilai mahasiswa yang mengambil matakuliah ini
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM nilai WHERE kode_matakuliah = ?")) {
            stmt.setString(1, kode);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus nilai terkait matakuliah: " + e.getMessage());
        }
        // Hapus relasi di jurusan_matakuliah
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM jurusan_matakuliah WHERE kode_matakuliah = ?")) {
            stmt.setString(1, kode);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus relasi jurusan-matakuliah: " + e.getMessage());
        }
        // Hapus matakuliah di database
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM matakuliah WHERE kode = ?")) {
            stmt.setString(1, kode);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus matakuliah di database: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, "Mata Kuliah berhasil dihapus.");
    }

    static void tambahMataKuliahKeJurusan() {
        StringBuilder sb = new StringBuilder("Daftar Jurusan:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT kode, nama FROM jurusan ORDER BY kode")) {
            while (rs.next()) {
                sb.append(rs.getString("kode")).append(" - ")
                  .append(rs.getString("nama")).append("\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load jurusan dari database: " + e.getMessage());
        }
        String kodeJurusan = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan kode jurusan:");
        if (kodeJurusan == null) return;
        sb = new StringBuilder("Daftar Mata Kuliah:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT kode, nama, sks FROM matakuliah ORDER BY kode")) {
            while (rs.next()) {
                sb.append(rs.getString("kode")).append(" - ")
                  .append(rs.getString("nama")).append(" (")
                  .append(rs.getInt("sks")).append(" SKS)\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load matakuliah dari database: " + e.getMessage());
        }
        String kodeMK = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan kode MK yang akan ditambahkan:");
        if (kodeMK == null) return;
        // Insert ke tabel jurusan_matakuliah
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO jurusan_matakuliah (kode_jurusan, kode_matakuliah) VALUES (?, ?) ON CONFLICT DO NOTHING")) {
            stmt.setString(1, kodeJurusan);
            stmt.setString(2, kodeMK);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Mata Kuliah berhasil ditambahkan ke jurusan.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal simpan relasi ke database: " + e.getMessage());
        }
    }
    // Hapus Mahasiswa
    static void hapusMahasiswa() {
        StringBuilder sb = new StringBuilder("Daftar Mahasiswa:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery(
                "SELECT nim, nama FROM mahasiswa ORDER BY nim")) {
            while (rs.next()) {
                sb.append(rs.getString("nim")).append(" - ")
                  .append(rs.getString("nama")).append("\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load mahasiswa dari database: " + e.getMessage());
        }
        String nim = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan NIM mahasiswa yang akan dihapus:");
        if (nim == null) return;
        mahasiswaList.removeIf(m -> m.nim.equals(nim));
        // Hapus nilai mahasiswa
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM nilai WHERE nim = ?")) {
            stmt.setString(1, nim);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus nilai mahasiswa: " + e.getMessage());
        }
        // Hapus mahasiswa di database
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM mahasiswa WHERE nim = ?")) {
            stmt.setString(1, nim);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus mahasiswa di database: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, "Mahasiswa berhasil dihapus.");
    }

    // c. Mahasiswa
    static void inputMahasiswaBaru() {
        String nim = JOptionPane.showInputDialog("NIM:");
        if (nim == null) return;
        String nama = JOptionPane.showInputDialog("Nama:");
        if (nama == null) return;
        // Ambil daftar jurusan dari database
        StringBuilder sb = new StringBuilder("Daftar Jurusan:\n");
        ArrayList<String> kodeJurusanList = new ArrayList<>();
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT kode, nama FROM jurusan ORDER BY kode")) {
            while (rs.next()) {
                sb.append(rs.getString("kode")).append(" - ")
                  .append(rs.getString("nama")).append("\n");
                kodeJurusanList.add(rs.getString("kode"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load jurusan dari database: " + e.getMessage());
            return;
        }
        String kodeJurusan = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan kode jurusan:");
        if (kodeJurusan == null) return;
        if (!kodeJurusanList.contains(kodeJurusan)) {
            JOptionPane.showMessageDialog(null, "Jurusan tidak ditemukan.");
            return;
        }
        // Insert ke database
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO mahasiswa (nim, nama, kode_jurusan) VALUES (?, ?, ?) ON CONFLICT (nim) DO NOTHING")) {
            stmt.setString(1, nim);
            stmt.setString(2, nama);
            stmt.setString(3, kodeJurusan);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal simpan ke database: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, "Mahasiswa berhasil ditambahkan.");
    }

    static void lihatListMahasiswa() {
        StringBuilder sb = new StringBuilder("Daftar Mahasiswa:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery(
                "SELECT m.nim, m.nama, j.nama AS jurusan FROM mahasiswa m LEFT JOIN jurusan j ON m.kode_jurusan = j.kode ORDER BY m.nim")) {
            while (rs.next()) {
                sb.append(rs.getString("nim")).append(" - ")
                  .append(rs.getString("nama")).append(" (")
                  .append(rs.getString("jurusan")).append(")\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load mahasiswa dari database: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    static void detailMahasiswaByNIM() {
        String nim = JOptionPane.showInputDialog("Masukkan NIM:");
        if (nim == null) return;
        StringBuilder sb = new StringBuilder();
        try (java.sql.Connection conn = Database.connect()) {
            // Ambil data mahasiswa dan jurusan
            try (java.sql.PreparedStatement stmt = conn.prepareStatement(
                "SELECT m.nim, m.nama, j.nama AS jurusan FROM mahasiswa m LEFT JOIN jurusan j ON m.kode_jurusan = j.kode WHERE m.nim = ?")) {
                stmt.setString(1, nim);
                try (java.sql.ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        sb.append("NIM: ").append(rs.getString("nim")).append("\n");
                        sb.append("Nama: ").append(rs.getString("nama")).append("\n");
                        sb.append("Jurusan: ").append(rs.getString("jurusan")).append("\n");
                    } else {
                        JOptionPane.showMessageDialog(null, "Mahasiswa tidak ditemukan.");
                        return;
                    }
                }
            }
            // Ambil nilai dan matakuliah
            sb.append("Nilai:\n");
            try (java.sql.PreparedStatement stmt = conn.prepareStatement(
                "SELECT mk.nama, n.nilai FROM nilai n JOIN matakuliah mk ON n.kode_matakuliah = mk.kode WHERE n.nim = ?")) {
                stmt.setString(1, nim);
                try (java.sql.ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        sb.append(rs.getString("nama")).append(": ").append(rs.getString("nilai")).append("\n");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load detail mahasiswa: " + e.getMessage());
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // d. Beri Nilai
    static void beriNilaiMahasiswa() {
        StringBuilder sb = new StringBuilder("Daftar Mahasiswa:\n");
        // Ambil daftar mahasiswa dari database
        ArrayList<String> nimList = new ArrayList<>();
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT nim, nama FROM mahasiswa ORDER BY nim")) {
            while (rs.next()) {
                sb.append(rs.getString("nim")).append(" - ")
                  .append(rs.getString("nama")).append("\n");
                nimList.add(rs.getString("nim"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load mahasiswa dari database: " + e.getMessage());
            return;
        }
        String nim = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan NIM mahasiswa:");
        if (nim == null) return;
        // Ambil daftar matkul yang sudah diambil mahasiswa (nilai masih NULL)
        sb = new StringBuilder("Mata Kuliah yang sudah diambil (belum dinilai):\n");
        ArrayList<String> kodeMKList = new ArrayList<>();
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "SELECT mk.kode, mk.nama, mk.sks FROM nilai n JOIN matakuliah mk ON n.kode_matakuliah = mk.kode WHERE n.nim = ? AND n.nilai IS NULL ORDER BY mk.kode")) {
            stmt.setString(1, nim);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sb.append(rs.getString("kode")).append(" - ")
                      .append(rs.getString("nama")).append(" (")
                      .append(rs.getInt("sks")).append(" SKS)\n");
                    kodeMKList.add(rs.getString("kode"));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load matakuliah yang diambil mahasiswa: " + e.getMessage());
            return;
        }
        if (kodeMKList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Mahasiswa ini belum ambil matakuliah atau semua sudah dinilai.");
            return;
        }
        String kodeMK = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan kode MK:");
        if (kodeMK == null) return;
        if (!kodeMKList.contains(kodeMK)) {
            JOptionPane.showMessageDialog(null, "Mata Kuliah tidak ditemukan pada daftar yang diambil mahasiswa ini.");
            return;
        }
        String nilai = JOptionPane.showInputDialog("Masukkan nilai (A/B/C/D/E):");
        if (nilai == null) return;
        // Update nilai di tabel nilai
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "UPDATE nilai SET nilai = ? WHERE nim = ? AND kode_matakuliah = ?")) {
            stmt.setString(1, nilai.toUpperCase());
            stmt.setString(2, nim);
            stmt.setString(3, kodeMK);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal simpan nilai ke database: " + e.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(null, "Nilai berhasil diberikan.");
    }

    // e. Hitung IP
    static void hitungIPMahasiswa() {
        String nim = JOptionPane.showInputDialog("Masukkan NIM mahasiswa:");
        if (nim == null) return;
        double totalIndeks = 0;
        int totalSKS = 0;
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "SELECT mk.sks, n.nilai FROM nilai n JOIN matakuliah mk ON n.kode_matakuliah = mk.kode WHERE n.nim = ?")) {
            stmt.setString(1, nim);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int sks = rs.getInt("sks");
                    String nilai = rs.getString("nilai");
                    int indeks = 0;
                    switch (nilai) {
                        case "A": indeks = 4; break;
                        case "B": indeks = 3; break;
                        case "C": indeks = 2; break;
                        case "D": indeks = 1; break;
                        case "E": indeks = 0; break;
                        default: indeks = 0; break;
                    }
                    totalIndeks += indeks * sks;
                    totalSKS += sks;
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal hitung IP: " + e.getMessage());
        }
        double ip = totalSKS == 0 ? 0 : totalIndeks / totalSKS;
        JOptionPane.showMessageDialog(null, "IP Mahasiswa: " + ip);
    }
    public static void main(String[] args) {
        while (true) {
            String menu = 
                "=== Sistem Informasi Akademik ===\n" +
                "1. Input Jurusan Baru\n" +
                "2. Lihat Daftar Jurusan\n" +
                "3. Hapus Jurusan\n" +
                "4. Input Mata Kuliah Baru\n" +
                "5. Lihat Daftar Mata Kuliah\n" +
                "6. Hapus Mata Kuliah\n" +
                "7. Tambah Mata Kuliah ke Jurusan\n" +
                "8. Input Mahasiswa Baru\n" +
                "9. Lihat List Mahasiswa\n" +
                "10. Detail Mahasiswa by NIM\n" +
                "11. Ambil Mata Kuliah (Mahasiswa)\n" +
                "12. Beri Nilai Mahasiswa\n" +
                "13. Hitung IP Mahasiswa\n" +
                "14. Hapus Mahasiswa\n" +
                "0. Keluar\n";
            String pilihan = JOptionPane.showInputDialog(menu + "\nPilih menu:");
            if (pilihan == null) break;
            switch (pilihan) {
                case "1":
                    inputJurusanBaru();
                    break;
                case "2":
                    lihatDaftarJurusan();
                    break;
                case "3":
                    hapusJurusan();
                    break;
                case "4":
                    inputMataKuliahBaru();
                    break;
                case "5":
                    lihatDaftarMataKuliah();
                    break;
                case "6":
                    hapusMataKuliah();
                    break;
                case "7":
                    tambahMataKuliahKeJurusan();
                    break;
                case "8":
                    inputMahasiswaBaru();
                    break;
                case "9":
                    lihatListMahasiswa();
                    break;
                case "10":
                    detailMahasiswaByNIM();
                    break;
                case "11":
                    ambilMataKuliahMahasiswa();
                    break;
                case "12":
                    beriNilaiMahasiswa();
                    break;
                case "13":
                    hitungIPMahasiswa();
                    break;
                case "14":
                    hapusMahasiswa();
                    break;
                case "0":
                    JOptionPane.showMessageDialog(null, "Keluar...");
                    return;
                default:
                    JOptionPane.showMessageDialog(null, "Pilihan tidak valid.");
                    break;
            }
        }
    }

    // Fungsi baru: Lihat Daftar Mata Kuliah
    static void lihatDaftarMataKuliah() {
        StringBuilder sb = new StringBuilder("Daftar Mata Kuliah:\n");
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT kode, nama, sks FROM matakuliah ORDER BY kode")) {
            while (rs.next()) {
                sb.append(rs.getString("kode")).append(" - ")
                  .append(rs.getString("nama")).append(" (")
                  .append(rs.getInt("sks")).append(" SKS)\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load matakuliah dari database: " + e.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // Fungsi: Mahasiswa ambil matakuliah
    static void ambilMataKuliahMahasiswa() {
        StringBuilder sb = new StringBuilder("Daftar Mahasiswa:\n");
        ArrayList<String> nimList = new ArrayList<>();
        try (java.sql.Connection conn = Database.connect();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT nim, nama FROM mahasiswa ORDER BY nim")) {
            while (rs.next()) {
                sb.append(rs.getString("nim")).append(" - ")
                  .append(rs.getString("nama")).append("\n");
                nimList.add(rs.getString("nim"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load mahasiswa dari database: " + e.getMessage());
            return;
        }
        String nim = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan NIM mahasiswa:");
        if (nim == null) return;
        // Ambil kode jurusan mahasiswa
        String kodeJurusan = null;
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement("SELECT kode_jurusan FROM mahasiswa WHERE nim = ?")) {
            stmt.setString(1, nim);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    kodeJurusan = rs.getString("kode_jurusan");
                } else {
                    JOptionPane.showMessageDialog(null, "Mahasiswa tidak ditemukan.");
                    return;
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal ambil jurusan mahasiswa: " + e.getMessage());
            return;
        }
    // Tidak perlu konfirmasi, langsung input kode MK setelah tampilkan daftar matkul jurusan
        // Ambil daftar matakuliah jurusan yang BELUM diambil mahasiswa
        sb = new StringBuilder("Daftar Mata Kuliah jurusan ini yang belum diambil:\n");
        ArrayList<String> kodeMKList = new ArrayList<>();
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "SELECT mk.kode, mk.nama, mk.sks FROM jurusan_matakuliah jm " +
                "JOIN matakuliah mk ON jm.kode_matakuliah = mk.kode " +
                "WHERE jm.kode_jurusan = ? AND mk.kode NOT IN (SELECT kode_matakuliah FROM nilai WHERE nim = ?) ORDER BY mk.kode")) {
            stmt.setString(1, kodeJurusan);
            stmt.setString(2, nim);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sb.append(rs.getString("kode")).append(" - ")
                      .append(rs.getString("nama")).append(" (")
                      .append(rs.getInt("sks")).append(" SKS)\n");
                    kodeMKList.add(rs.getString("kode"));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal load matakuliah jurusan: " + e.getMessage());
            return;
        }
        if (kodeMKList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Semua mata kuliah jurusan ini sudah diambil mahasiswa, tidak ada yang bisa diambil lagi.");
            return;
        }
        String kodeMK = JOptionPane.showInputDialog(sb.toString() + "\nMasukkan kode MK yang ingin diambil:");
        if (kodeMK == null) return;
        if (!kodeMKList.contains(kodeMK)) {
            JOptionPane.showMessageDialog(null, "Mata Kuliah tidak ditemukan pada jurusan ini atau sudah diambil.");
            return;
        }
        // Insert ke tabel nilai dengan nilai NULL
        try (java.sql.Connection conn = Database.connect();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO nilai (nim, kode_matakuliah, nilai) VALUES (?, ?, NULL)")) {
            stmt.setString(1, nim);
            stmt.setString(2, kodeMK);
            stmt.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal ambil matakuliah: " + e.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(null, "Mata Kuliah berhasil diambil mahasiswa.");
    }
}

