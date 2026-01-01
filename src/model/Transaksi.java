package model;

import java.io.Serializable;

public class Transaksi implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tanggal;
    private String keterangan;
    private String kategori;
    private String jenis;
    private double jumlah;

    public Transaksi(String tanggal, String keterangan,
                     String kategori, String jenis, double jumlah) {
        this.tanggal = tanggal;
        this.keterangan = keterangan;
        this.kategori = kategori;
        this.jenis = jenis;
        this.jumlah = jumlah;
    }

    public String getTanggal() { return tanggal; }
    public String getKeterangan() { return keterangan; }
    public String getKategori() { return kategori; }
    public String getJenis() { return jenis; }
    public double getJumlah() { return jumlah; }
}
