package com.projectuas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Pengeluaran extends Transaksi {

    public Pengeluaran(int id, LocalDate tanggal, String kategori,
                       BigDecimal nominal, String deskripsi) {

        super(id, tanggal, kategori, nominal, deskripsi);
    }

    @Override
    public String getJenis() {
        return "Pengeluaran";
    }
}
