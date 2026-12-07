package com.projectuas;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

import com.projectuas.database.PenyimpananData;
import com.projectuas.model.RiwayatTabungan;
import com.projectuas.model.TargetTabungan;
import com.projectuas.service.PerhitunganKeuangan;

public class Main {

    static Scanner input = new Scanner(System.in);
    static PerhitunganKeuangan kalkulator = new PerhitunganKeuangan();

    // Array 1D paralel untuk menyimpan transaksi
    static String[] jenis = new String[100];
    static String[] nama = new String[100];
    static String[] kategori = new String[100];
    static String[] keterangan = new String[100];
    static BigDecimal[] jumlah = new BigDecimal[100];
    static LocalDate[] tanggal = new LocalDate[100];
    static int totalTransaksi = 0;

    // Array 1D untuk menyimpan Target Tabungan & Riwayat Tabungan
    static TargetTabungan[] daftarTarget = new TargetTabungan[50];
    static int totalTarget = 0;

    static RiwayatTabungan[] daftarRiwayatTabungan = new RiwayatTabungan[100];
    static int totalRiwayatTabungan = 0;

    public static void main(String[] args) {

        try {
            PenyimpananData.buatFileJikaBelumAda();
            totalTransaksi = PenyimpananData.bacaTransaksi(
                    jenis, nama, kategori, jumlah, keterangan, tanggal);
            totalTarget = PenyimpananData.bacaTargetTabungan(daftarTarget);
            totalRiwayatTabungan = PenyimpananData.bacaRiwayatTabungan(daftarRiwayatTabungan);

            // Jika Excel masih kosong, isi minimal 5 data contoh awal untuk pengujian
            if (totalTransaksi == 0) {
                muatDataContohAwal();
            }

            System.out.println("Data dimuat -> Transaksi: " + totalTransaksi
                    + " | Target Tabungan: " + totalTarget);

        } catch (IOException e) {
            System.out.println("Gagal mengakses file Excel: " + e.getMessage());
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
            System.out.println("7. Hapus Transaksi");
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
                    menuTargetTabungan();
                    break;
                case 7:
                    menuHapusTransaksi();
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

    // Mengisi 5 data transaksi contoh & 1 target tabungan (Dana Darurat) jika Excel masih kosong
    static void muatDataContohAwal() throws IOException {
        String[] contohJenis = {"Pemasukan", "Pemasukan", "Pengeluaran", "Pengeluaran", "Pengeluaran"};
        String[] contohNama = {"Uang Saku Bulanan", "Freelance Web", "Makan Siang Kampus", "Bensin Motor", "Kuota Internet"};
        String[] contohKategori = {"Uang Saku", "Gaji", "Konsumsi", "Transportasi", "Tagihan"};
        BigDecimal[] contohJumlah = {
                new BigDecimal("1500000"),
                new BigDecimal("750000"),
                new BigDecimal("25000"),
                new BigDecimal("50000"),
                new BigDecimal("100000")
        };
        String[] contohKet = {"Kiriman orang tua", "Project kecil", "Warung dekat kampus", "Pertamax full", "Paket bulanan"};

        for (int i = 0; i < 5; i++) {
            jenis[i] = contohJenis[i];
            nama[i] = contohNama[i];
            kategori[i] = contohKategori[i];
            jumlah[i] = contohJumlah[i];
            keterangan[i] = contohKet[i];
            tanggal[i] = LocalDate.now();
        }
        totalTransaksi = 5;
        PenyimpananData.simpanTransaksi(jenis, nama, kategori, jumlah, keterangan, tanggal, totalTransaksi);

        daftarTarget[0] = new TargetTabungan(1, "Dana Darurat", new BigDecimal("1000000"), new BigDecimal("25000"));
        totalTarget = 1;
        PenyimpananData.simpanTargetTabungan(daftarTarget, totalTarget);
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

        jenis[totalTransaksi] = jenisTransaksi;
        nama[totalTransaksi] = namaTransaksi;
        kategori[totalTransaksi] = kategoriTransaksi;
        jumlah[totalTransaksi] = nominal;
        keterangan[totalTransaksi] = catatan;
        tanggal[totalTransaksi] = LocalDate.now();
        totalTransaksi++;

        try {
            PenyimpananData.simpanTransaksi(
                    jenis, nama, kategori, jumlah, keterangan, tanggal, totalTransaksi);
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

    // ================= FITUR 7: HAPUS TRANSAKSI =================
    static void menuHapusTransaksi() {
        System.out.println("\n===== HAPUS TRANSAKSI =====");
        if (totalTransaksi == 0) {
            System.out.println("Belum ada transaksi yang dapat dihapus.");
            return;
        }

        for (int i = 0; i < totalTransaksi; i++) {
            System.out.println((i + 1) + ". [" + tanggal[i] + "] "
                    + jenis[i] + " - " + nama[i] + " (Rp" + jumlah[i] + ")");
        }

        System.out.print("\nMasukkan nomor transaksi yang ingin dihapus (0 untuk batal): ");
        String nomorInput = input.nextLine();

        int nomorUrut;
        try {
            nomorUrut = Integer.parseInt(nomorInput);
        } catch (NumberFormatException e) {
            System.out.println("Input harus berupa angka!");
            return;
        }

        if (nomorUrut == 0) {
            System.out.println("Penghapusan dibatalkan.");
            return;
        }

        hapusTransaksi(nomorUrut);
    }

    // Static method berparameter untuk menghapus elemen array 1D paralel
    static void hapusTransaksi(int nomorUrut) {
        if (nomorUrut < 1 || nomorUrut > totalTransaksi) {
            System.out.println("Nomor transaksi tidak valid! Pilih antara 1 sampai " + totalTransaksi + ".");
            return;
        }

        int index = nomorUrut - 1;

        // Validasi agar penghapusan pemasukan tidak membuat saldo bebas menjadi minus
        if (jenis[index].equals("Pemasukan")) {
            BigDecimal sisaSaldoJikaDihapus = hitungSaldoTersedia().subtract(jumlah[index]);
            if (sisaSaldoJikaDihapus.compareTo(BigDecimal.ZERO) < 0) {
                System.out.println("Gagal menghapus! Pemasukan ini sudah terpakai untuk pengeluaran atau tabungan.");
                return;
            }
        }

        String namaDihapus = nama[index];
        BigDecimal nominalDihapus = jumlah[index];

        // Menggeser elemen array ke kiri untuk menutup indeks yang dihapus
        for (int i = index; i < totalTransaksi - 1; i++) {
            jenis[i] = jenis[i + 1];
            nama[i] = nama[i + 1];
            kategori[i] = kategori[i + 1];
            jumlah[i] = jumlah[i + 1];
            keterangan[i] = keterangan[i + 1];
            tanggal[i] = tanggal[i + 1];
        }

        // Membersihkan referensi elemen terakhir
        int indeksAkhir = totalTransaksi - 1;
        jenis[indeksAkhir] = null;
        nama[indeksAkhir] = null;
        kategori[indeksAkhir] = null;
        jumlah[indeksAkhir] = null;
        keterangan[indeksAkhir] = null;
        tanggal[indeksAkhir] = null;

        totalTransaksi--;

        try {
            PenyimpananData.simpanTransaksi(
                    jenis, nama, kategori, jumlah, keterangan, tanggal, totalTransaksi);
            System.out.println("Transaksi \"" + namaDihapus + "\" (Rp" + nominalDihapus + ") berhasil dihapus!");
        } catch (IOException e) {
            System.out.println("Gagal memperbarui file Excel: " + e.getMessage());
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

    // Method menghitung total seluruh tabungan yang sudah dialokasikan
    static BigDecimal hitungTotalSemuaTabungan() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < totalTarget; i++) {
            total = total.add(daftarTarget[i].getTotalTerkumpul());
        }
        return total;
    }

    // Method menghitung saldo tersedia (Pemasukan - Pengeluaran - Tabungan)
    static BigDecimal hitungSaldoTersedia() {
        return kalkulator.hitungSaldo(
                hitungPemasukan(),
                hitungPengeluaran(),
                hitungTotalSemuaTabungan()
        );
    }

    // Method menampilkan ringkasan keuangan
    static void tampilkanRingkasan() {
        BigDecimal pemasukan = hitungPemasukan();
        BigDecimal pengeluaran = hitungPengeluaran();
        BigDecimal totalTabungan = hitungTotalSemuaTabungan();
        BigDecimal saldo = kalkulator.hitungSaldo(pemasukan, pengeluaran, totalTabungan);

        System.out.println("\n===== RINGKASAN KEUANGAN =====");
        System.out.println("Total Pemasukan       : Rp" + pemasukan);
        System.out.println("Total Pengeluaran     : Rp" + pengeluaran);
        System.out.println("Dialokasikan Tabungan : Rp" + totalTabungan);
        System.out.println("Saldo Bebas Tersedia  : Rp" + saldo);

        if (saldo.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Status Keuangan       : Surplus");
        } else if (saldo.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Status Keuangan       : Defisit");
        } else {
            System.out.println("Status Keuangan       : Seimbang");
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

    // ================= FITUR 6: TARGET TABUNGAN =================
    static void menuTargetTabungan() {
        int subPilihan;
        do {
            System.out.println("\n================================");
            System.out.println("        TARGET TABUNGAN");
            System.out.println("================================");
            System.out.println("1. Tambah Target Tabungan");
            System.out.println("2. Setor / Nabung ke Target");
            System.out.println("3. Tarik Dana ke Dompet Utama");
            System.out.println("4. Lihat Daftar & Progres Target");
            System.out.println("5. Cari / Saring Target Tabungan");
            System.out.println("6. Lihat Riwayat Tabungan");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.println("================================");
            System.out.print("Pilih sub-menu: ");

            String subInput = input.nextLine();
            try {
                subPilihan = Integer.parseInt(subInput);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka yang valid!");
                subPilihan = -1;
                continue;
            }

            switch (subPilihan) {
                case 1:
                    tambahTargetTabungan();
                    break;
                case 2:
                    setorTabungan();
                    break;
                case 3:
                    tarikTabungan();
                    break;
                case 4:
                    tampilkanDaftarTarget();
                    break;
                case 5:
                    cariTargetTabungan();
                    break;
                case 6:
                    tampilkanRiwayatTabungan();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Pilihan sub-menu tidak tersedia!");
            }
        } while (subPilihan != 0);
    }

    static void tambahTargetTabungan() {
        if (totalTarget >= daftarTarget.length) {
            System.out.println("Kapasitas target tabungan penuh!");
            return;
        }

        System.out.println("\n===== TAMBAH TARGET TABUNGAN =====");
        System.out.print("Nama barang / tujuan: ");
        String namaBarang = input.nextLine();
        if (namaBarang.trim().isEmpty()) {
            System.out.println("Nama barang tidak boleh kosong!");
            return;
        }

        try {
            System.out.print("Harga / Nominal Target: Rp");
            BigDecimal harga = new BigDecimal(input.nextLine());

            System.out.print("Target menabung per hari: Rp");
            BigDecimal targetHarian = new BigDecimal(input.nextLine());

            int idBaru = (totalTarget == 0) ? 1 : daftarTarget[totalTarget - 1].getId() + 1;
            daftarTarget[totalTarget] = new TargetTabungan(idBaru, namaBarang, harga, targetHarian);
            totalTarget++;

            PenyimpananData.simpanTargetTabungan(daftarTarget, totalTarget);
            System.out.println("Target tabungan berhasil ditambahkan!");

        } catch (NumberFormatException e) {
            System.out.println("Input harus berupa angka!");
        } catch (IllegalArgumentException | IOException e) {
            System.out.println("Gagal menambah target: " + e.getMessage());
        }
    }

    static void setorTabungan() {
        if (totalTarget == 0) {
            System.out.println("Belum ada target tabungan. Silakan buat target terlebih dahulu.");
            return;
        }

        tampilkanDaftarTarget();
        BigDecimal saldoBebas = hitungSaldoTersedia();
        System.out.println("\nSaldo bebas yang tersedia untuk ditabung: Rp" + saldoBebas);

        try {
            System.out.print("Masukkan ID Target tujuan: ");
            int idTarget = Integer.parseInt(input.nextLine());

            TargetTabungan targetDipilih = null;
            for (int i = 0; i < totalTarget; i++) {
                if (daftarTarget[i].getId() == idTarget) {
                    targetDipilih = daftarTarget[i];
                    break;
                }
            }

            if (targetDipilih == null) {
                System.out.println("ID Target tidak ditemukan!");
                return;
            }

            System.out.print("Nominal yang disetor: Rp");
            BigDecimal nominal = new BigDecimal(input.nextLine());

            if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Nominal setoran harus lebih dari 0!");
                return;
            }

            if (nominal.compareTo(saldoBebas) > 0) {
                System.out.println("Saldo bebas tidak mencukupi! Maksimal setoran: Rp" + saldoBebas);
                return;
            }

            targetDipilih.tambahTabungan(nominal);

            if (totalRiwayatTabungan < daftarRiwayatTabungan.length) {
                int idRiwayat = totalRiwayatTabungan + 1;
                daftarRiwayatTabungan[totalRiwayatTabungan] =
                        new RiwayatTabungan(idRiwayat, idTarget, LocalDate.now(), nominal);
                totalRiwayatTabungan++;
            }

            PenyimpananData.simpanTargetTabungan(daftarTarget, totalTarget);
            PenyimpananData.simpanRiwayatTabungan(daftarRiwayatTabungan, totalRiwayatTabungan);
            System.out.println("Setoran tabungan berhasil dicatat!");

        } catch (NumberFormatException e) {
            System.out.println("Input harus berupa angka yang valid!");
        } catch (IllegalArgumentException | IOException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }

    // Mengembalikan dana dari pos tabungan ke dompet utama (Saldo Bebas Tersedia)
    static void tarikTabungan() {
        if (totalTarget == 0) {
            System.out.println("Belum ada target tabungan.");
            return;
        }

        tampilkanDaftarTarget();

        try {
            System.out.print("\nMasukkan ID Target yang ingin ditarik dananya: ");
            int idTarget = Integer.parseInt(input.nextLine());

            TargetTabungan targetDipilih = null;
            for (int i = 0; i < totalTarget; i++) {
                if (daftarTarget[i].getId() == idTarget) {
                    targetDipilih = daftarTarget[i];
                    break;
                }
            }

            if (targetDipilih == null) {
                System.out.println("ID Target tidak ditemukan!");
                return;
            }

            if (targetDipilih.getTotalTerkumpul().compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Saldo pada target ini masih Rp0, tidak ada dana yang bisa ditarik.");
                return;
            }

            System.out.println("Dana terkumpul pada target ini: Rp" + targetDipilih.getTotalTerkumpul());
            System.out.print("Nominal yang ingin ditarik ke dompet utama: Rp");
            BigDecimal nominal = new BigDecimal(input.nextLine());

            targetDipilih.tarikTabungan(nominal);

            if (totalRiwayatTabungan < daftarRiwayatTabungan.length) {
                int idRiwayat = totalRiwayatTabungan + 1;
                // Disimpan negatif sebagai penanda transaksi penarikan
                daftarRiwayatTabungan[totalRiwayatTabungan] =
                        new RiwayatTabungan(idRiwayat, idTarget, LocalDate.now(), nominal.negate());
                totalRiwayatTabungan++;
            }

            PenyimpananData.simpanTargetTabungan(daftarTarget, totalTarget);
            PenyimpananData.simpanRiwayatTabungan(daftarRiwayatTabungan, totalRiwayatTabungan);
            System.out.println("Dana sebesar Rp" + nominal + " berhasil dikembalikan ke dompet utama!");
            System.out.println("Saldo bebas tersedia sekarang: Rp" + hitungSaldoTersedia());

        } catch (NumberFormatException e) {
            System.out.println("Input harus berupa angka yang valid!");
        } catch (IllegalArgumentException | IOException e) {
            System.out.println("Gagal menarik dana: " + e.getMessage());
        }
    }

    static void tampilkanDaftarTarget() {
        System.out.println("\n===== DAFTAR & PROGRES TARGET TABUNGAN =====");
        if (totalTarget == 0) {
            System.out.println("Belum ada target tabungan.");
            return;
        }

        for (int i = 0; i < totalTarget; i++) {
            TargetTabungan t = daftarTarget[i];
            BigDecimal kekurangan = t.getKekurangan();
            long estimasiHari = kalkulator.hitungEstimasiHari(kekurangan, t.getTargetHarian());
            String status = (kekurangan.compareTo(BigDecimal.ZERO) == 0)
                    ? "TERCAPAI"
                    : "BELUM TERCAPAI (Estimasi " + estimasiHari + " hari lagi)";

            System.out.println("\n[ID: " + t.getId() + "] " + t.getNamaBarang());
            System.out.println("Target Harga   : Rp" + t.getHarga());
            System.out.println("Terkumpul      : Rp" + t.getTotalTerkumpul() + " (" + t.getPersentase() + "%)");
            System.out.println("Kekurangan     : Rp" + kekurangan);
            System.out.println("Target Harian  : Rp" + t.getTargetHarian());
            System.out.println("Status         : " + status);
        }
    }

    static void cariTargetTabungan() {
        if (totalTarget == 0) {
            System.out.println("Belum ada target tabungan.");
            return;
        }

        System.out.println("\n===== CARI / SARING TARGET TABUNGAN =====");
        System.out.print("Masukkan nama barang (atau ketik 'belum' / 'tercapai'): ");
        String keyword = input.nextLine().toLowerCase();

        boolean ditemukan = false;
        for (int i = 0; i < totalTarget; i++) {
            TargetTabungan t = daftarTarget[i];
            boolean tercapai = t.getKekurangan().compareTo(BigDecimal.ZERO) == 0;
            String statusTeks = tercapai ? "tercapai" : "belum tercapai";

            if (t.getNamaBarang().toLowerCase().contains(keyword) || statusTeks.contains(keyword)) {
                System.out.println("- [ID: " + t.getId() + "] " + t.getNamaBarang()
                        + " | Terkumpul: Rp" + t.getTotalTerkumpul() + "/" + t.getHarga()
                        + " (" + t.getPersentase() + "%) | Status: "
                        + (tercapai ? "TERCAPAI" : "BELUM TERCAPAI"));
                ditemukan = true;
            }
        }

        if (!ditemukan) {
            System.out.println("Target tabungan tidak ditemukan.");
        }
    }

    static void tampilkanRiwayatTabungan() {
        System.out.println("\n===== RIWAYAT SETORAN & PENARIKAN TABUNGAN =====");
        if (totalRiwayatTabungan == 0) {
            System.out.println("Belum ada riwayat aktivitas tabungan.");
            return;
        }

        for (int i = 0; i < totalRiwayatTabungan; i++) {
            RiwayatTabungan r = daftarRiwayatTabungan[i];
            boolean isPenarikan = r.getNominal().compareTo(BigDecimal.ZERO) < 0;
            String jenisAktivitas = isPenarikan ? "PENARIKAN" : "SETORAN  ";
            BigDecimal nominalTampil = r.getNominal().abs();

            System.out.println((i + 1) + ". [" + jenisAktivitas + "] Tanggal: " + r.getTanggal()
                    + " | ID Target: " + r.getIdTarget()
                    + " | Nominal: Rp" + nominalTampil);
        }
    }
}