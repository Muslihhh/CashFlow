
package com.projectuas;

import com.projectuas.model.*;
import com.projectuas.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        PengelolaKeuangan keuangan = new PengelolaKeuangan();

        PengelolaTabungan tabungan = new PengelolaTabungan();

        PerhitunganKeuangan perhitungan =
                new PerhitunganKeuangan();

        // Menambahkan pemasukan
        keuangan.tambahTransaksi(
            new Pemasukan(
                1,
                LocalDate.now(),
                "Uang Saku",
                new BigDecimal("1000000"),
                "Uang saku bulanan"
            )
        );

        // Menambahkan pengeluaran
        keuangan.tambahTransaksi(
            new Pengeluaran(
                2,
                LocalDate.now(),
                "Makanan",
                new BigDecimal("50000"),
                "Membeli makan"
            )
        );

        // Membuat target tabungan
        TargetTabungan keyboard = new TargetTabungan(
            1,
            "Keyboard",
            new BigDecimal("500000"),
            new BigDecimal("20000")
        );

        tabungan.tambahTarget(keyboard);

        // Konfirmasi tabungan
        tabungan.konfirmasiTabungan(
            1,
            new BigDecimal("100000"),
            LocalDate.now()
        );

        // Menghitung keuangan
        BigDecimal pemasukan = keuangan.hitungPemasukan();

        BigDecimal pengeluaran = keuangan.hitungPengeluaran();

        BigDecimal totalTabungan = tabungan.hitungTotalTabungan();

        BigDecimal saldo = perhitungan.hitungSaldo(
            pemasukan,
            pengeluaran,
            totalTabungan
        );

        long estimasi = perhitungan.hitungEstimasiHari(
            keyboard.getKekurangan(),
            keyboard.getTargetHarian()
        );

        // Menampilkan hasil
        System.out.println("===== CASH FLOW MANAGER =====");

        System.out.println("Total Pemasukan : Rp" + pemasukan);

        System.out.println("Total Pengeluaran : Rp" + pengeluaran);

        System.out.println("Total Tabungan : Rp" + totalTabungan);

        System.out.println("Saldo Tersedia : Rp" + saldo);

        System.out.println("\n===== TARGET TABUNGAN =====");

        System.out.println("Nama Barang : " + keyboard.getNamaBarang());

        System.out.println("Harga Barang : Rp" + keyboard.getHarga());

        System.out.println("Tabungan : Rp" + keyboard.getTotalTerkumpul());

        System.out.println("Kekurangan : Rp" + keyboard.getKekurangan());

        System.out.println("Progres : " + keyboard.getPersentase() + "%");

        System.out.println("Estimasi : " + estimasi + " hari");
    }
}
