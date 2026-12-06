
package com.projectuas;

import com.projectuas.database.PenyimpananData;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    static Scanner input = new Scanner(System.in);

    // Array untuk menyimpan transaksi
    static String[] jenis = new String[100];
    static String[] nama = new String[100];
    static String[] kategori = new String[100];
    static String[] keterangan = new String[100];
    static BigDecimal[] jumlah = new BigDecimal[100];
    static LocalDate[] tanggal = new LocalDate[100];

    static int totalTransaksi = 0;

    public static void main(String[] args) {

        // Membuat file Excel jika belum tersedia
        try {
            PenyimpananData.buatFileJikaBelumAda();
            System.out.println("File Excel siap digunakan!");

        } catch (IOException e) {
            System.out.println("Gagal membuat Excel: " + e.getMessage());
            return;
        }
        try {
    totalTransaksi = PenyimpananData.bacaTransaksi(
        jenis,
        nama,
        kategori,
        jumlah,
        keterangan,
        tanggal
    );

    System.out.println(
        "Data transaksi dimuat: " + totalTransaksi
    );

} catch (IOException e) {
    System.out.println("Gagal membaca Excel: " + e.getMessage());
    return;
}

        int pilihan;

        do {
            System.out.println("\n================================");
            System.out.println("       CASH FLOW MANAGER");
            System.out.println("================================");
            System.out.println("1. Tambah Pemasukan");
            System.out.println("2. Tambah Pengeluaran");
            System.out.println("3. Lihat Riwayat Transaksi");
            System.out.println("4. Ringkasan Keuangan");
            System.out.println("5. Cari Transaksi");
            System.out.println("6. Target Tabungan");
            System.out.println("0. Keluar");
            System.out.println("================================");

            System.out.print("Pilih menu: ");
            String pilihanInput = input.nextLine();

            try {
                pilihan = Integer.parseInt(pilihanInput);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka yang valid!");
                pilihan = -1;
                continue;
            }

            switch (pilihan) {

                case 1:
                    tambahTransaksi("Pemasukan");
                    break;

                case 2:
                    tambahTransaksi("Pengeluaran");
                    break;

                case 3:
                    tampilkanRiwayat();
                    break;

                case 4:
                    tampilkanRingkasan();
                    break;

                case 5:
                    cariTransaksi();
                    break;

                case 6:
                    System.out.println(
                        "Fitur target tabungan akan diintegrasikan berikutnya."
                    );
                    break;

                case 0:
                    System.out.println("Terima kasih telah menggunakan CashFlowManager!");
                    break;

                default:
                    System.out.println("Pilihan menu tidak tersedia!");
            }

        } while (pilihan != 0);

        input.close();
    }

    // Method menambahkan transaksi
    static void tambahTransaksi(String jenisTransaksi) {

        if (totalTransaksi >= 100) {
            System.out.println("Kapasitas transaksi sudah penuh!");
            return;
        }

        System.out.println("\n===== TAMBAH " + jenisTransaksi.toUpperCase() + " =====");

        System.out.print("Nama transaksi: ");
        String namaTransaksi = input.nextLine();

        if (namaTransaksi.trim().isEmpty()) {
            System.out.println("Nama transaksi tidak boleh kosong!");
            return;
        }

        System.out.print("Kategori: ");
        String kategoriTransaksi = input.nextLine();

        if (kategoriTransaksi.trim().isEmpty()) {
            System.out.println("Kategori tidak boleh kosong!");
            return;
        }

        System.out.print("Jumlah uang: Rp");
        String nominalInput = input.nextLine();

        BigDecimal nominal;

        try {
            nominal = new BigDecimal(nominalInput);
        } catch (NumberFormatException e) {
            System.out.println("Nominal harus berupa angka!");
            return;
        }

        if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Nominal harus lebih dari nol!");
            return;
        }

        System.out.print("Keterangan: ");
        String catatan = input.nextLine();

        // Menyimpan data ke array
        jenis[totalTransaksi] = jenisTransaksi;
        nama[totalTransaksi] = namaTransaksi;
        kategori[totalTransaksi] = kategoriTransaksi;
        jumlah[totalTransaksi] = nominal;
        keterangan[totalTransaksi] = catatan;
        tanggal[totalTransaksi] = LocalDate.now();

        totalTransaksi++;
        try {
    PenyimpananData.simpanTransaksi(
        jenis,
        nama,
        kategori,
        jumlah,
        keterangan,
        tanggal,
        totalTransaksi
    );

} catch (IOException e) {
    System.out.println("Gagal menyimpan transaksi: " + e.getMessage());
}
        System.out.println("\nTransaksi berhasil ditambahkan!");
    }

    // Method menampilkan seluruh transaksi
    static void tampilkanRiwayat() {

        System.out.println("\n===== RIWAYAT TRANSAKSI =====");

        if (totalTransaksi == 0) {
            System.out.println("Belum ada transaksi.");
            return;
        }

        for (int i = 0; i < totalTransaksi; i++) {

            System.out.println("\nTransaksi ke-" + (i + 1));
            System.out.println("Tanggal    : " + tanggal[i]);
            System.out.println("Jenis      : " + jenis[i]);
            System.out.println("Nama       : " + nama[i]);
            System.out.println("Kategori   : " + kategori[i]);
            System.out.println("Jumlah     : Rp" + jumlah[i]);
            System.out.println("Keterangan : " + keterangan[i]);
        }
    }

    // Method menghitung total pemasukan
    static BigDecimal hitungPemasukan() {

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < totalTransaksi; i++) {
            if (jenis[i].equals("Pemasukan")) {
                total = total.add(jumlah[i]);
            }
        }

        return total;
    }

    // Method menghitung total pengeluaran
    static BigDecimal hitungPengeluaran() {

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < totalTransaksi; i++) {
            if (jenis[i].equals("Pengeluaran")) {
                total = total.add(jumlah[i]);
            }
        }

        return total;
    }

    // Method menghitung saldo dengan dua parameter
    static BigDecimal hitungSaldo(
        BigDecimal pemasukan,
        BigDecimal pengeluaran
    ) {
        return pemasukan.subtract(pengeluaran);
    }

    // Method menampilkan ringkasan keuangan
    static void tampilkanRingkasan() {

        BigDecimal pemasukan = hitungPemasukan();
        BigDecimal pengeluaran = hitungPengeluaran();

        BigDecimal saldo = hitungSaldo(pemasukan, pengeluaran);

        System.out.println("\n===== RINGKASAN KEUANGAN =====");
        System.out.println("Total Pemasukan   : Rp" + pemasukan);
        System.out.println("Total Pengeluaran : Rp" + pengeluaran);
        System.out.println("Saldo Tersedia    : Rp" + saldo);

        if (saldo.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Status Keuangan   : Surplus");
        } else if (saldo.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Status Keuangan   : Defisit");
        } else {
            System.out.println("Status Keuangan   : Seimbang");
        }
    }

    // Method mencari transaksi berdasarkan nama atau kategori
    static void cariTransaksi() {

        System.out.println("\n===== CARI TRANSAKSI =====");
        System.out.print("Masukkan nama atau kategori: ");

        String keyword = input.nextLine();

        boolean ditemukan = false;

        for (int i = 0; i < totalTransaksi; i++) {

            if (nama[i].toLowerCase().contains(keyword.toLowerCase())
                || kategori[i].toLowerCase().contains(keyword.toLowerCase())) {

                System.out.println("\nNama     : " + nama[i]);
                System.out.println("Jenis    : " + jenis[i]);
                System.out.println("Kategori : " + kategori[i]);
                System.out.println("Jumlah   : Rp" + jumlah[i]);

                ditemukan = true;
            }
        }

        if (!ditemukan) {
            System.out.println("Transaksi tidak ditemukan.");
        }
    }
}
