package pertemuan3;

import java.util.HashMap;
import java.util.Map;

class Mahasiswa {
    String nim;
    String nama;
    Jurusan jurusan;
    Map<MataKuliah, String> indeksNilai = new HashMap<>();

    Mahasiswa(String nim, String nama, Jurusan jurusan) {
        this.nim = nim;
        this.nama = nama;
        this.jurusan = jurusan;
    }

    public String toString() {
        return nim + " - " + nama + " (" + jurusan.nama + ")";
    }
}

