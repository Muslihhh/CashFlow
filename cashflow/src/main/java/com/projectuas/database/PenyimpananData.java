package com.projectuas.database;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.projectuas.model.RiwayatTabungan;
import com.projectuas.model.TargetTabungan;

public class PenyimpananData {

    private static final String NAMA_FILE = "CashFlowData.xlsx";

    // Membuat sheet dan header
    private static void buatSheet(
            Workbook workbook,
            String namaSheet,
            String... header) {

        Sheet sheet = workbook.createSheet(namaSheet);

        Row barisHeader = sheet.createRow(0);

        for (int i = 0; i < header.length; i++) {
            barisHeader.createCell(i).setCellValue(header[i]);
        }
    }

    // Membuat file Excel jika belum tersedia
    public static void buatFileJikaBelumAda()
            throws IOException {

        Path lokasiFile = Path.of(NAMA_FILE);

        if (Files.exists(lokasiFile)) {
            System.out.println("File Excel sudah tersedia.");
            return;
        }

        try (Workbook workbook = new XSSFWorkbook()) {

            buatSheet(workbook, "Transaksi",
                    "ID", "Tanggal", "Jenis", "Nama",
                    "Kategori", "Nominal", "Deskripsi");

            buatSheet(workbook, "TargetTabungan",
                    "ID", "Nama Barang", "Harga",
                    "Target Harian", "Total Terkumpul");

            buatSheet(workbook, "RiwayatTabungan",
                    "ID", "ID Target", "Tanggal", "Nominal");

            buatSheet(workbook, "Kategori",
                    "ID", "Nama Kategori");

            try (OutputStream output =
                    Files.newOutputStream(lokasiFile)) {

                workbook.write(output);
            }
        }

        System.out.println("File Excel berhasil dibuat!");
    }

    // Menyimpan seluruh transaksi dari array ke Excel
    public static void simpanTransaksi(
            String[] jenis,
            String[] nama,
            String[] kategori,
            BigDecimal[] jumlah,
            String[] keterangan,
            LocalDate[] tanggal,
            int totalTransaksi) throws IOException {

        Path lokasiFile = Path.of(NAMA_FILE);

        try (InputStream input = Files.newInputStream(lokasiFile);
             Workbook workbook = WorkbookFactory.create(input)) {

            Sheet sheet = workbook.getSheet("Transaksi");

            if (sheet == null) {
                throw new IOException("Sheet Transaksi tidak ditemukan.");
            }

            // Menghapus data lama, tetapi mempertahankan header
            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row baris = sheet.getRow(i);

                if (baris != null) {
                    sheet.removeRow(baris);
                }
            }

            // Menulis ulang seluruh data dari array
            for (int i = 0; i < totalTransaksi; i++) {

                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(
                        tanggal[i].toString());
                row.createCell(2).setCellValue(jenis[i]);
                row.createCell(3).setCellValue(nama[i]);
                row.createCell(4).setCellValue(kategori[i]);

                // Nominal disimpan sebagai teks agar presisi terjaga
                row.createCell(5).setCellValue(
                        jumlah[i].toPlainString());

                row.createCell(6).setCellValue(keterangan[i]);
            }

            // Menulis perubahan ke file Excel
            try (OutputStream output =
                    Files.newOutputStream(lokasiFile)) {

                workbook.write(output);
            }
        }

        System.out.println("Transaksi berhasil disimpan ke Excel!");
    }

    // Membaca transaksi dari Excel ke array
    public static int bacaTransaksi(
            String[] jenis,
            String[] nama,
            String[] kategori,
            BigDecimal[] jumlah,
            String[] keterangan,
            LocalDate[] tanggal) throws IOException {

        Path lokasiFile = Path.of(NAMA_FILE);

        if (!Files.exists(lokasiFile)) {
            return 0;
        }

        int total = 0;

        DataFormatter formatter = new DataFormatter();

        try (InputStream input = Files.newInputStream(lokasiFile);
             Workbook workbook = WorkbookFactory.create(input)) {

            Sheet sheet = workbook.getSheet("Transaksi");

            if (sheet == null) {
                return 0;
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                if (total >= jenis.length) {
                    break;
                }

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                String namaTransaksi =
                        formatter.formatCellValue(row.getCell(3));

                if (namaTransaksi.isEmpty()) {
                    continue;
                }

                tanggal[total] = LocalDate.parse(
                        formatter.formatCellValue(row.getCell(1)));

                jenis[total] =
                        formatter.formatCellValue(row.getCell(2));

                nama[total] = namaTransaksi;

                kategori[total] =
                        formatter.formatCellValue(row.getCell(4));

                jumlah[total] = new BigDecimal(
                        formatter.formatCellValue(row.getCell(5)));

                keterangan[total] =
                        formatter.formatCellValue(row.getCell(6));

                total++;
            }
        }

        return total;
    }

    // Menyimpan array TargetTabungan ke sheet TargetTabungan
    public static void simpanTargetTabungan(
            TargetTabungan[] daftarTarget,
            int totalTarget) throws IOException {

        Path lokasiFile = Path.of(NAMA_FILE);

        try (InputStream input = Files.newInputStream(lokasiFile);
             Workbook workbook = WorkbookFactory.create(input)) {

            Sheet sheet = workbook.getSheet("TargetTabungan");
            if (sheet == null) {
                throw new IOException("Sheet TargetTabungan tidak ditemukan.");
            }

            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row baris = sheet.getRow(i);
                if (baris != null) {
                    sheet.removeRow(baris);
                }
            }

            for (int i = 0; i < totalTarget; i++) {
                TargetTabungan t = daftarTarget[i];
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(t.getId());
                row.createCell(1).setCellValue(t.getNamaBarang());
                row.createCell(2).setCellValue(t.getHarga().toPlainString());
                row.createCell(3).setCellValue(t.getTargetHarian().toPlainString());
                row.createCell(4).setCellValue(t.getTotalTerkumpul().toPlainString());
            }

            try (OutputStream output = Files.newOutputStream(lokasiFile)) {
                workbook.write(output);
            }
        }
    }

    // Membaca sheet TargetTabungan ke array 1D
    public static int bacaTargetTabungan(TargetTabungan[] daftarTarget) throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        if (!Files.exists(lokasiFile)) {
            return 0;
        }

        int total = 0;
        DataFormatter formatter = new DataFormatter();

        try (InputStream input = Files.newInputStream(lokasiFile);
             Workbook workbook = WorkbookFactory.create(input)) {

            Sheet sheet = workbook.getSheet("TargetTabungan");
            if (sheet == null) {
                return 0;
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                if (total >= daftarTarget.length) {
                    break;
                }

                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String namaBarang = formatter.formatCellValue(row.getCell(1));
                if (namaBarang.isEmpty()) {
                    continue;
                }

                int id = Integer.parseInt(formatter.formatCellValue(row.getCell(0)));
                BigDecimal harga = new BigDecimal(formatter.formatCellValue(row.getCell(2)));
                BigDecimal targetHarian = new BigDecimal(formatter.formatCellValue(row.getCell(3)));
                BigDecimal terkumpul = new BigDecimal(formatter.formatCellValue(row.getCell(4)));

                TargetTabungan target = new TargetTabungan(id, namaBarang, harga, targetHarian);
                target.setTotalTerkumpul(terkumpul);

                daftarTarget[total] = target;
                total++;
            }
        }
        return total;
    }

    // Menyimpan array RiwayatTabungan ke sheet RiwayatTabungan
    public static void simpanRiwayatTabungan(
            RiwayatTabungan[] daftarRiwayat,
            int totalRiwayat) throws IOException {

        Path lokasiFile = Path.of(NAMA_FILE);

        try (InputStream input = Files.newInputStream(lokasiFile);
             Workbook workbook = WorkbookFactory.create(input)) {

            Sheet sheet = workbook.getSheet("RiwayatTabungan");
            if (sheet == null) {
                throw new IOException("Sheet RiwayatTabungan tidak ditemukan.");
            }

            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row baris = sheet.getRow(i);
                if (baris != null) {
                    sheet.removeRow(baris);
                }
            }

            for (int i = 0; i < totalRiwayat; i++) {
                RiwayatTabungan r = daftarRiwayat[i];
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(r.getId());
                row.createCell(1).setCellValue(r.getIdTarget());
                row.createCell(2).setCellValue(r.getTanggal().toString());
                row.createCell(3).setCellValue(r.getNominal().toPlainString());
            }

            try (OutputStream output = Files.newOutputStream(lokasiFile)) {
                workbook.write(output);
            }
        }
    }

    // Membaca sheet RiwayatTabungan ke array 1D
    public static int bacaRiwayatTabungan(RiwayatTabungan[] daftarRiwayat) throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        if (!Files.exists(lokasiFile)) {
            return 0;
        }

        int total = 0;
        DataFormatter formatter = new DataFormatter();

        try (InputStream input = Files.newInputStream(lokasiFile);
             Workbook workbook = WorkbookFactory.create(input)) {

            Sheet sheet = workbook.getSheet("RiwayatTabungan");
            if (sheet == null) {
                return 0;
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                if (total >= daftarRiwayat.length) {
                    break;
                }

                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String idStr = formatter.formatCellValue(row.getCell(0));
                if (idStr.isEmpty()) {
                    continue;
                }

                int id = Integer.parseInt(idStr);
                int idTarget = Integer.parseInt(formatter.formatCellValue(row.getCell(1)));
                LocalDate tanggal = LocalDate.parse(formatter.formatCellValue(row.getCell(2)));
                BigDecimal nominal = new BigDecimal(formatter.formatCellValue(row.getCell(3)));

                daftarRiwayat[total] = new RiwayatTabungan(id, idTarget, tanggal, nominal);
                total++;
            }
        }
        return total;
    }
}