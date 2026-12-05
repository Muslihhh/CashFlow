package com.projectuas.service;

import com.projectuas.model.Transaksi;
import com.projectuas.model.Pemasukan;
import com.projectuas.model.Pengeluaran;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PengelolaKeuangan {

    private List<Transaksi> daftarTransaksi = new ArrayList<>();

    public void tambahTransaksi(Transaksi transaksi) {
        daftarTransaksi.add(transaksi);
    }

    public List<Transaksi> getDaftarTransaksi() {
        return new ArrayList<>(daftarTransaksi);
    }

    public BigDecimal hitungPemasukan() {
        BigDecimal total = BigDecimal.ZERO;

        for (Transaksi transaksi : daftarTransaksi) {
            if (transaksi instanceof Pemasukan) {
                total = total.add(transaksi.getNominal());
            }
        }

        return total;
    }

    public BigDecimal hitungPengeluaran() {
        BigDecimal total = BigDecimal.ZERO;

        for (Transaksi transaksi : daftarTransaksi) {
            if (transaksi instanceof Pengeluaran) {
                total = total.add(transaksi.getNominal());
            }
        }

        return total;
    }

    public void hapusTransaksi(int id) {
        daftarTransaksi.removeIf(
            transaksi -> transaksi.getId() == id
        );
    }
}
