package com.projectuas;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Scanner;

import com.projectuas.database.PenyimpananData;
import com.projectuas.service.PerhitunganKeuangan;

public class Main {
    static Scanner input = new Scanner(System.in);
    static PerhitunganKeuangan kalkulator = new PerhitunganKeuangan();

    // Array transaksi
    static String[] jenis = new String[100];
    static String[] nama = new String[100];
    static String[] kategori = new String[100];
    static String[] keterangan = new String[100];
    static BigDecimal[] jumlah = new BigDecimal[100];
    static LocalDate[] tanggal = new LocalDate[100];
    static int totalTransaksi = 0;

    // Array target tabungan (tanpa objek TargetTabungan)
    static int[] idTarget = new int[50];
    static String[] namaBarang = new String[50];
    static BigDecimal[] hargaTarget = new BigDecimal[50];
    static BigDecimal[] targetHarian = new BigDecimal[50];
    static BigDecimal[] totalTerkumpul = new BigDecimal[50];
    static int totalTarget = 0;

    // Array riwayat tabungan (tanpa objek RiwayatTabungan)
    static int[] idRiwayat = new int[100];
    static int[] idTargetRiwayat = new int[100];
    static LocalDate[] tanggalRiwayat = new LocalDate[100];
    static BigDecimal[] nominalRiwayat = new BigDecimal[100];
    static int totalRiwayatTabungan = 0;

    public static void main(String[] args) {
        try {
            PenyimpananData.buatFileJikaBelumAda();
            totalTransaksi = PenyimpananData.bacaTransaksi(
                    jenis, nama, kategori, jumlah, keterangan, tanggal);
            totalTarget = PenyimpananData.bacaTargetTabungan(
                    idTarget, namaBarang, hargaTarget, targetHarian, totalTerkumpul);
            totalRiwayatTabungan = PenyimpananData.bacaRiwayatTabungan(
                    idRiwayat, idTargetRiwayat, tanggalRiwayat, nominalRiwayat);

            if (totalTransaksi == 0) muatDataContohAwal();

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

            try {
                pilihan = Integer.parseInt(input.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka yang valid!");
                pilihan = -1;
                continue;
            }

            switch (pilihan) {
                case 1 -> tambahTransaksi("Pemasukan");
                case 2 -> tambahTransaksi("Pengeluaran");
                case 3 -> tampilkanRiwayat();
                case 4 -> tampilkanRingkasan();
                case 5 -> cariTransaksi();
                case 6 -> menuTargetTabungan();
                case 7 -> menuHapusTransaksi();
                case 0 -> System.out.println("Terima kasih telah menggunakan CashFlowManager!");
                default -> System.out.println("Pilihan menu tidak tersedia!");
            }
        } while (pilihan != 0);
        input.close();
    }

    static void muatDataContohAwal() throws IOException {
        String[] contohJenis = {"Pemasukan", "Pemasukan", "Pengeluaran", "Pengeluaran", "Pengeluaran"};
        String[] contohNama = {"Uang Saku Bulanan", "Freelance Web", "Makan Siang Kampus", "Bensin Motor", "Kuota Internet"};
        String[] contohKategori = {"Uang Saku", "Gaji", "Konsumsi", "Transportasi", "Tagihan"};
        BigDecimal[] contohJumlah = {new BigDecimal("1500000"), new BigDecimal("750000"),
                new BigDecimal("25000"), new BigDecimal("50000"), new BigDecimal("100000")};
        String[] contohKet = {"Kiriman orang tua", "Project kecil", "Warung dekat kampus", "Pertamax full", "Paket bulanan"};

        for (int i = 0; i < 5; i++) {
            jenis[i] = contohJenis[i]; nama[i] = contohNama[i];
            kategori[i] = contohKategori[i]; jumlah[i] = contohJumlah[i];
            keterangan[i] = contohKet[i]; tanggal[i] = LocalDate.now();
        }
        totalTransaksi = 5;
        PenyimpananData.simpanTransaksi(jenis, nama, kategori, jumlah, keterangan, tanggal, totalTransaksi);

        idTarget[0] = 1;
        namaBarang[0] = "Dana Darurat";
        hargaTarget[0] = new BigDecimal("1000000");
        targetHarian[0] = new BigDecimal("25000");
        totalTerkumpul[0] = BigDecimal.ZERO;
        totalTarget = 1;
        PenyimpananData.simpanTargetTabungan(idTarget, namaBarang, hargaTarget,
                targetHarian, totalTerkumpul, totalTarget);
    }

    static void tambahTransaksi(String jenisTransaksi) {
        if (totalTransaksi >= jenis.length) {
            System.out.println("Kapasitas transaksi sudah penuh!"); return;
        }
        System.out.println("\n===== TAMBAH " + jenisTransaksi.toUpperCase() + " =====");
        System.out.print("Nama transaksi: ");
        String namaTransaksi = input.nextLine();
        if (namaTransaksi.trim().isEmpty()) { System.out.println("Nama transaksi tidak boleh kosong!"); return; }
        System.out.print("Kategori: ");
        String kategoriTransaksi = input.nextLine();
        if (kategoriTransaksi.trim().isEmpty()) { System.out.println("Kategori tidak boleh kosong!"); return; }
        System.out.print("Jumlah uang: Rp");
        BigDecimal nominal;
        try { nominal = new BigDecimal(input.nextLine()); }
        catch (NumberFormatException e) { System.out.println("Nominal harus berupa angka!"); return; }
        if (nominal.compareTo(BigDecimal.ZERO) <= 0) { System.out.println("Nominal harus lebih dari nol!"); return; }
        System.out.print("Keterangan: ");
        String catatan = input.nextLine();

        jenis[totalTransaksi] = jenisTransaksi; nama[totalTransaksi] = namaTransaksi;
        kategori[totalTransaksi] = kategoriTransaksi; jumlah[totalTransaksi] = nominal;
        keterangan[totalTransaksi] = catatan; tanggal[totalTransaksi] = LocalDate.now();
        totalTransaksi++;
        try { PenyimpananData.simpanTransaksi(jenis, nama, kategori, jumlah, keterangan, tanggal, totalTransaksi); }
        catch (IOException e) { System.out.println("Gagal menyimpan transaksi: " + e.getMessage()); }
        System.out.println("\nTransaksi berhasil ditambahkan!");
    }

    static void tampilkanRiwayat() {
        System.out.println("\n===== RIWAYAT TRANSAKSI =====");
        if (totalTransaksi == 0) { System.out.println("Belum ada transaksi."); return; }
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

    static void menuHapusTransaksi() {
        System.out.println("\n===== HAPUS TRANSAKSI =====");
        if (totalTransaksi == 0) { System.out.println("Belum ada transaksi yang dapat dihapus."); return; }
        for (int i = 0; i < totalTransaksi; i++)
            System.out.println((i + 1) + ". [" + tanggal[i] + "] " + jenis[i] + " - " + nama[i] + " (Rp" + jumlah[i] + ")");
        System.out.print("\nMasukkan nomor transaksi yang ingin dihapus (0 untuk batal): ");
        int nomorUrut;
        try { nomorUrut = Integer.parseInt(input.nextLine()); }
        catch (NumberFormatException e) { System.out.println("Input harus berupa angka!"); return; }
        if (nomorUrut == 0) { System.out.println("Penghapusan dibatalkan."); return; }
        hapusTransaksi(nomorUrut);
    }

    static void hapusTransaksi(int nomorUrut) {
        if (nomorUrut < 1 || nomorUrut > totalTransaksi) {
            System.out.println("Nomor transaksi tidak valid! Pilih antara 1 sampai " + totalTransaksi + "."); return;
        }
        int index = nomorUrut - 1;
        if (jenis[index].equals("Pemasukan") && hitungSaldoTersedia().subtract(jumlah[index]).compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Gagal menghapus! Pemasukan ini sudah terpakai untuk pengeluaran atau tabungan."); return;
        }
        String namaDihapus = nama[index];
        BigDecimal nominalDihapus = jumlah[index];
        for (int i = index; i < totalTransaksi - 1; i++) {
            jenis[i] = jenis[i + 1]; nama[i] = nama[i + 1]; kategori[i] = kategori[i + 1];
            jumlah[i] = jumlah[i + 1]; keterangan[i] = keterangan[i + 1]; tanggal[i] = tanggal[i + 1];
        }
        int akhir = --totalTransaksi;
        jenis[akhir] = null; nama[akhir] = null; kategori[akhir] = null;
        jumlah[akhir] = null; keterangan[akhir] = null; tanggal[akhir] = null;
        try {
            PenyimpananData.simpanTransaksi(jenis, nama, kategori, jumlah, keterangan, tanggal, totalTransaksi);
            System.out.println("Transaksi \"" + namaDihapus + "\" (Rp" + nominalDihapus + ") berhasil dihapus!");
        } catch (IOException e) { System.out.println("Gagal memperbarui file Excel: " + e.getMessage()); }
    }

    static BigDecimal hitungPemasukan() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < totalTransaksi; i++) if (jenis[i].equals("Pemasukan")) total = total.add(jumlah[i]);
        return total;
    }
    static BigDecimal hitungPengeluaran() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < totalTransaksi; i++) if (jenis[i].equals("Pengeluaran")) total = total.add(jumlah[i]);
        return total;
    }
    static BigDecimal hitungTotalSemuaTabungan() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < totalTarget; i++) total = total.add(totalTerkumpul[i]);
        return total;
    }
    static BigDecimal hitungSaldoTersedia() {
        return kalkulator.hitungSaldo(hitungPemasukan(), hitungPengeluaran(), hitungTotalSemuaTabungan());
    }

    static void tampilkanRingkasan() {
        BigDecimal pemasukan = hitungPemasukan(), pengeluaran = hitungPengeluaran();
        BigDecimal totalTabungan = hitungTotalSemuaTabungan();
        BigDecimal saldo = kalkulator.hitungSaldo(pemasukan, pengeluaran, totalTabungan);
        System.out.println("\n===== RINGKASAN KEUANGAN =====");
        System.out.println("Total Pemasukan       : Rp" + pemasukan);
        System.out.println("Total Pengeluaran     : Rp" + pengeluaran);
        System.out.println("Dialokasikan Tabungan : Rp" + totalTabungan);
        System.out.println("Saldo Bebas Tersedia  : Rp" + saldo);
        if (saldo.compareTo(BigDecimal.ZERO) > 0) System.out.println("Status Keuangan       : Surplus");
        else if (saldo.compareTo(BigDecimal.ZERO) < 0) System.out.println("Status Keuangan       : Defisit");
        else System.out.println("Status Keuangan       : Seimbang");
    }

    static void cariTransaksi() {
        System.out.println("\n===== CARI TRANSAKSI =====");
        System.out.print("Masukkan nama atau kategori: ");
        String keyword = input.nextLine().toLowerCase();
        boolean ditemukan = false;
        for (int i = 0; i < totalTransaksi; i++) {
            if (nama[i].toLowerCase().contains(keyword) || kategori[i].toLowerCase().contains(keyword)) {
                System.out.println("\nNama     : " + nama[i]);
                System.out.println("Jenis    : " + jenis[i]);
                System.out.println("Kategori : " + kategori[i]);
                System.out.println("Jumlah   : Rp" + jumlah[i]);
                ditemukan = true;
            }
        }
        if (!ditemukan) System.out.println("Transaksi tidak ditemukan.");
    }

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
            try { subPilihan = Integer.parseInt(input.nextLine()); }
            catch (NumberFormatException e) { System.out.println("Masukkan angka yang valid!"); subPilihan = -1; continue; }
            switch (subPilihan) {
                case 1 -> tambahTargetTabungan();
                case 2 -> setorTabungan();
                case 3 -> tarikTabungan();
                case 4 -> tampilkanDaftarTarget();
                case 5 -> cariTargetTabungan();
                case 6 -> tampilkanRiwayatTabungan();
                case 0 -> { }
                default -> System.out.println("Pilihan sub-menu tidak tersedia!");
            }
        } while (subPilihan != 0);
    }

    static void tambahTargetTabungan() {
        if (totalTarget >= idTarget.length) { System.out.println("Kapasitas target tabungan penuh!"); return; }
        System.out.println("\n===== TAMBAH TARGET TABUNGAN =====");
        System.out.print("Nama barang / tujuan: ");
        String namaBaru = input.nextLine();
        if (namaBaru.trim().isEmpty()) { System.out.println("Nama barang tidak boleh kosong!"); return; }
        try {
            System.out.print("Harga / Nominal Target: Rp");
            BigDecimal harga = new BigDecimal(input.nextLine());
            System.out.print("Target menabung per hari: Rp");
            BigDecimal harian = new BigDecimal(input.nextLine());
            if (harga.compareTo(BigDecimal.ZERO) <= 0 || harian.compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalArgumentException("Harga dan target harian harus lebih dari 0");
            int idBaru = totalTarget == 0 ? 1 : idTarget[totalTarget - 1] + 1;
            idTarget[totalTarget] = idBaru; namaBarang[totalTarget] = namaBaru;
            hargaTarget[totalTarget] = harga; targetHarian[totalTarget] = harian;
            totalTerkumpul[totalTarget] = BigDecimal.ZERO; totalTarget++;
            PenyimpananData.simpanTargetTabungan(idTarget, namaBarang, hargaTarget, targetHarian, totalTerkumpul, totalTarget);
            System.out.println("Target tabungan berhasil ditambahkan!");
        } catch (NumberFormatException e) { System.out.println("Input harus berupa angka!"); }
        catch (IllegalArgumentException | IOException e) { System.out.println("Gagal menambah target: " + e.getMessage()); }
    }

    static int cariIndexTarget(int id) {
        for (int i = 0; i < totalTarget; i++) if (idTarget[i] == id) return i;
        return -1;
    }

    static void tambahRiwayat(int idTargetTujuan, BigDecimal nominal) {
        if (totalRiwayatTabungan >= idRiwayat.length) return;
        idRiwayat[totalRiwayatTabungan] = totalRiwayatTabungan == 0 ? 1 : idRiwayat[totalRiwayatTabungan - 1] + 1;
        idTargetRiwayat[totalRiwayatTabungan] = idTargetTujuan;
        tanggalRiwayat[totalRiwayatTabungan] = LocalDate.now();
        nominalRiwayat[totalRiwayatTabungan] = nominal;
        totalRiwayatTabungan++;
    }

    static void setorTabungan() {
        if (totalTarget == 0) { System.out.println("Belum ada target tabungan. Silakan buat target terlebih dahulu."); return; }
        tampilkanDaftarTarget();
        BigDecimal saldoBebas = hitungSaldoTersedia();
        System.out.println("\nSaldo bebas yang tersedia untuk ditabung: Rp" + saldoBebas);
        try {
            System.out.print("Masukkan ID Target tujuan: ");
            int id = Integer.parseInt(input.nextLine());
            int index = cariIndexTarget(id);
            if (index == -1) { System.out.println("ID Target tidak ditemukan!"); return; }
            System.out.print("Nominal yang disetor: Rp");
            BigDecimal nominal = new BigDecimal(input.nextLine());
            if (nominal.compareTo(BigDecimal.ZERO) <= 0) { System.out.println("Nominal setoran harus lebih dari 0!"); return; }
            if (nominal.compareTo(saldoBebas) > 0) { System.out.println("Saldo bebas tidak mencukupi! Maksimal setoran: Rp" + saldoBebas); return; }
            totalTerkumpul[index] = totalTerkumpul[index].add(nominal);
            tambahRiwayat(id, nominal);
            PenyimpananData.simpanTargetTabungan(idTarget, namaBarang, hargaTarget, targetHarian, totalTerkumpul, totalTarget);
            PenyimpananData.simpanRiwayatTabungan(idRiwayat, idTargetRiwayat, tanggalRiwayat, nominalRiwayat, totalRiwayatTabungan);
            System.out.println("Setoran tabungan berhasil dicatat!");
        } catch (NumberFormatException e) { System.out.println("Input harus berupa angka yang valid!"); }
        catch (IOException e) { System.out.println("Terjadi kesalahan: " + e.getMessage()); }
    }

    static void tarikTabungan() {
        if (totalTarget == 0) { System.out.println("Belum ada target tabungan."); return; }
        tampilkanDaftarTarget();
        try {
            System.out.print("\nMasukkan ID Target yang ingin ditarik dananya: ");
            int id = Integer.parseInt(input.nextLine());
            int index = cariIndexTarget(id);
            if (index == -1) { System.out.println("ID Target tidak ditemukan!"); return; }
            if (totalTerkumpul[index].compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Saldo pada target ini masih Rp0, tidak ada dana yang bisa ditarik."); return;
            }
            System.out.println("Dana terkumpul pada target ini: Rp" + totalTerkumpul[index]);
            System.out.print("Nominal yang ingin ditarik ke dompet utama: Rp");
            BigDecimal nominal = new BigDecimal(input.nextLine());
            if (nominal.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Nominal penarikan harus lebih dari 0");
            if (nominal.compareTo(totalTerkumpul[index]) > 0) throw new IllegalArgumentException("Nominal penarikan melebihi saldo tabungan");
            totalTerkumpul[index] = totalTerkumpul[index].subtract(nominal);
            tambahRiwayat(id, nominal.negate());
            PenyimpananData.simpanTargetTabungan(idTarget, namaBarang, hargaTarget, targetHarian, totalTerkumpul, totalTarget);
            PenyimpananData.simpanRiwayatTabungan(idRiwayat, idTargetRiwayat, tanggalRiwayat, nominalRiwayat, totalRiwayatTabungan);
            System.out.println("Dana sebesar Rp" + nominal + " berhasil dikembalikan ke dompet utama!");
            System.out.println("Saldo bebas tersedia sekarang: Rp" + hitungSaldoTersedia());
        } catch (NumberFormatException e) { System.out.println("Input harus berupa angka yang valid!"); }
        catch (IllegalArgumentException | IOException e) { System.out.println("Gagal menarik dana: " + e.getMessage()); }
    }

    static BigDecimal hitungKekurangan(int index) {
        return hargaTarget[index].subtract(totalTerkumpul[index]).max(BigDecimal.ZERO);
    }
    static BigDecimal hitungPersentase(int index) {
        if (hargaTarget[index].compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        return totalTerkumpul[index].multiply(new BigDecimal("100"))
                .divide(hargaTarget[index], 2, RoundingMode.HALF_UP);
    }

    static void tampilkanDaftarTarget() {
        System.out.println("\n===== DAFTAR & PROGRES TARGET TABUNGAN =====");
        if (totalTarget == 0) { System.out.println("Belum ada target tabungan."); return; }
        for (int i = 0; i < totalTarget; i++) {
            BigDecimal kekurangan = hitungKekurangan(i);
            long estimasiHari = kalkulator.hitungEstimasiHari(kekurangan, targetHarian[i]);
            String status = kekurangan.compareTo(BigDecimal.ZERO) == 0 ? "TERCAPAI" : "BELUM TERCAPAI (Estimasi " + estimasiHari + " hari lagi)";
            System.out.println("\n[ID: " + idTarget[i] + "] " + namaBarang[i]);
            System.out.println("Target Harga   : Rp" + hargaTarget[i]);
            System.out.println("Terkumpul      : Rp" + totalTerkumpul[i] + " (" + hitungPersentase(i) + "%)");
            System.out.println("Kekurangan     : Rp" + kekurangan);
            System.out.println("Target Harian  : Rp" + targetHarian[i]);
            System.out.println("Status         : " + status);
        }
    }

    static void cariTargetTabungan() {
        if (totalTarget == 0) { System.out.println("Belum ada target tabungan."); return; }
        System.out.println("\n===== CARI / SARING TARGET TABUNGAN =====");
        System.out.print("Masukkan nama barang (atau ketik 'belum' / 'tercapai'): ");
        String keyword = input.nextLine().toLowerCase();
        boolean ditemukan = false;
        for (int i = 0; i < totalTarget; i++) {
            boolean tercapai = hitungKekurangan(i).compareTo(BigDecimal.ZERO) == 0;
            String statusTeks = tercapai ? "tercapai" : "belum tercapai";
            if (namaBarang[i].toLowerCase().contains(keyword) || statusTeks.contains(keyword)) {
                System.out.println("- [ID: " + idTarget[i] + "] " + namaBarang[i]
                        + " | Terkumpul: Rp" + totalTerkumpul[i] + "/" + hargaTarget[i]
                        + " (" + hitungPersentase(i) + "%) | Status: "
                        + (tercapai ? "TERCAPAI" : "BELUM TERCAPAI"));
                ditemukan = true;
            }
        }
        if (!ditemukan) System.out.println("Target tabungan tidak ditemukan.");
    }

    static void tampilkanRiwayatTabungan() {
        System.out.println("\n===== RIWAYAT SETORAN & PENARIKAN TABUNGAN =====");
        if (totalRiwayatTabungan == 0) { System.out.println("Belum ada riwayat aktivitas tabungan."); return; }
        for (int i = 0; i < totalRiwayatTabungan; i++) {
            boolean penarikan = nominalRiwayat[i].compareTo(BigDecimal.ZERO) < 0;
            String jenisAktivitas = penarikan ? "PENARIKAN" : "SETORAN  ";
            System.out.println((i + 1) + ". [" + jenisAktivitas + "] Tanggal: " + tanggalRiwayat[i]
                    + " | ID Target: " + idTargetRiwayat[i]
                    + " | Nominal: Rp" + nominalRiwayat[i].abs());
        }
    }
}
