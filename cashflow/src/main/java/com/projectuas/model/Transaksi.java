package com.projectuas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Transaksi {

    private int id;
    private LocalDate tanggal;
    private String kategori;
    private BigDecimal nominal;
    private String deskripsi;

    public Transaksi(int id, LocalDate tanggal, String kategori,
                     BigDecimal nominal, String deskripsi) {

        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0");
        }

        this.id = id;
        this.tanggal = tanggal;
        this.kategori = kategori;
        this.nominal = nominal;
        this.deskripsi = deskripsi;
    }

    public int getId() {
        return id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getKategori() {
        return kategori;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public abstract String getJenis();
}
