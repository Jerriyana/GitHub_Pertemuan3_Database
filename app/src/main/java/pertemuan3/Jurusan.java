package pertemuan3;

import java.util.ArrayList;

class Jurusan {
    String kode;
    String nama;
    ArrayList<MataKuliah> mataKuliahList = new ArrayList<>();

    Jurusan(String kode, String nama) {
        this.kode = kode;
        this.nama = nama;
    }

    public String toString() {
        return kode + " - " + nama;
    }
}
