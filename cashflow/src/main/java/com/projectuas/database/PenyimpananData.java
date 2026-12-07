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

public class PenyimpananData {
    private static final String NAMA_FILE = "CashFlowData.xlsx";

    private static void buatSheet(Workbook workbook, String namaSheet, String... header) {
        Sheet sheet = workbook.createSheet(namaSheet);
        Row barisHeader = sheet.createRow(0);
        for (int i = 0; i < header.length; i++) barisHeader.createCell(i).setCellValue(header[i]);
    }

    public static void buatFileJikaBelumAda() throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        if (Files.exists(lokasiFile)) {
            System.out.println("File Excel sudah tersedia.");
            return;
        }
        try (Workbook workbook = new XSSFWorkbook()) {
            buatSheet(workbook, "Transaksi", "ID", "Tanggal", "Jenis", "Nama", "Kategori", "Nominal", "Deskripsi");
            buatSheet(workbook, "TargetTabungan", "ID", "Nama Barang", "Harga", "Target Harian", "Total Terkumpul");
            buatSheet(workbook, "RiwayatTabungan", "ID", "ID Target", "Tanggal", "Nominal");
            buatSheet(workbook, "Kategori", "ID", "Nama Kategori");
            try (OutputStream output = Files.newOutputStream(lokasiFile)) { workbook.write(output); }
        }
        System.out.println("File Excel berhasil dibuat!");
    }

    public static void simpanTransaksi(String[] jenis, String[] nama, String[] kategori,
            BigDecimal[] jumlah, String[] keterangan, LocalDate[] tanggal, int totalTransaksi) throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        try (InputStream input = Files.newInputStream(lokasiFile); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet("Transaksi");
            if (sheet == null) throw new IOException("Sheet Transaksi tidak ditemukan.");
            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row row = sheet.getRow(i);
                if (row != null) sheet.removeRow(row);
            }
            for (int i = 0; i < totalTransaksi; i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(tanggal[i].toString());
                row.createCell(2).setCellValue(jenis[i]);
                row.createCell(3).setCellValue(nama[i]);
                row.createCell(4).setCellValue(kategori[i]);
                row.createCell(5).setCellValue(jumlah[i].toPlainString());
                row.createCell(6).setCellValue(keterangan[i]);
            }
            try (OutputStream output = Files.newOutputStream(lokasiFile)) { workbook.write(output); }
        }
        System.out.println("Transaksi berhasil disimpan ke Excel!");
    }

    public static int bacaTransaksi(String[] jenis, String[] nama, String[] kategori,
            BigDecimal[] jumlah, String[] keterangan, LocalDate[] tanggal) throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        if (!Files.exists(lokasiFile)) return 0;
        int total = 0;
        DataFormatter formatter = new DataFormatter();
        try (InputStream input = Files.newInputStream(lokasiFile); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet("Transaksi");
            if (sheet == null) return 0;
            for (int i = 1; i <= sheet.getLastRowNum() && total < jenis.length; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String namaTransaksi = formatter.formatCellValue(row.getCell(3));
                if (namaTransaksi.isEmpty()) continue;
                tanggal[total] = LocalDate.parse(formatter.formatCellValue(row.getCell(1)));
                jenis[total] = formatter.formatCellValue(row.getCell(2));
                nama[total] = namaTransaksi;
                kategori[total] = formatter.formatCellValue(row.getCell(4));
                jumlah[total] = new BigDecimal(formatter.formatCellValue(row.getCell(5)));
                keterangan[total] = formatter.formatCellValue(row.getCell(6));
                total++;
            }
        }
        return total;
    }

    // Menyimpan data target menggunakan array paralel.
    public static void simpanTargetTabungan(int[] idTarget, String[] namaBarang,
            BigDecimal[] hargaTarget, BigDecimal[] targetHarian, BigDecimal[] totalTerkumpul,
            int totalTarget) throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        try (InputStream input = Files.newInputStream(lokasiFile); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet("TargetTabungan");
            if (sheet == null) throw new IOException("Sheet TargetTabungan tidak ditemukan.");
            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row row = sheet.getRow(i);
                if (row != null) sheet.removeRow(row);
            }
            for (int i = 0; i < totalTarget; i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(idTarget[i]);
                row.createCell(1).setCellValue(namaBarang[i]);
                row.createCell(2).setCellValue(hargaTarget[i].toPlainString());
                row.createCell(3).setCellValue(targetHarian[i].toPlainString());
                row.createCell(4).setCellValue(totalTerkumpul[i].toPlainString());
            }
            try (OutputStream output = Files.newOutputStream(lokasiFile)) { workbook.write(output); }
        }
    }

    // Membaca data target ke array paralel.
    public static int bacaTargetTabungan(int[] idTarget, String[] namaBarang,
            BigDecimal[] hargaTarget, BigDecimal[] targetHarian, BigDecimal[] totalTerkumpul) throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        if (!Files.exists(lokasiFile)) return 0;
        int total = 0;
        DataFormatter formatter = new DataFormatter();
        try (InputStream input = Files.newInputStream(lokasiFile); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet("TargetTabungan");
            if (sheet == null) return 0;
            for (int i = 1; i <= sheet.getLastRowNum() && total < idTarget.length; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String nama = formatter.formatCellValue(row.getCell(1));
                if (nama.isEmpty()) continue;
                idTarget[total] = Integer.parseInt(formatter.formatCellValue(row.getCell(0)));
                namaBarang[total] = nama;
                hargaTarget[total] = new BigDecimal(formatter.formatCellValue(row.getCell(2)));
                targetHarian[total] = new BigDecimal(formatter.formatCellValue(row.getCell(3)));
                totalTerkumpul[total] = new BigDecimal(formatter.formatCellValue(row.getCell(4)));
                total++;
            }
        }
        return total;
    }

    public static void simpanRiwayatTabungan(int[] idRiwayat, int[] idTargetRiwayat,
            LocalDate[] tanggalRiwayat, BigDecimal[] nominalRiwayat, int totalRiwayat) throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        try (InputStream input = Files.newInputStream(lokasiFile); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet("RiwayatTabungan");
            if (sheet == null) throw new IOException("Sheet RiwayatTabungan tidak ditemukan.");
            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row row = sheet.getRow(i);
                if (row != null) sheet.removeRow(row);
            }
            for (int i = 0; i < totalRiwayat; i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(idRiwayat[i]);
                row.createCell(1).setCellValue(idTargetRiwayat[i]);
                row.createCell(2).setCellValue(tanggalRiwayat[i].toString());
                row.createCell(3).setCellValue(nominalRiwayat[i].toPlainString());
            }
            try (OutputStream output = Files.newOutputStream(lokasiFile)) { workbook.write(output); }
        }
    }

    public static int bacaRiwayatTabungan(int[] idRiwayat, int[] idTargetRiwayat,
            LocalDate[] tanggalRiwayat, BigDecimal[] nominalRiwayat) throws IOException {
        Path lokasiFile = Path.of(NAMA_FILE);
        if (!Files.exists(lokasiFile)) return 0;
        int total = 0;
        DataFormatter formatter = new DataFormatter();
        try (InputStream input = Files.newInputStream(lokasiFile); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet("RiwayatTabungan");
            if (sheet == null) return 0;
            for (int i = 1; i <= sheet.getLastRowNum() && total < idRiwayat.length; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String id = formatter.formatCellValue(row.getCell(0));
                if (id.isEmpty()) continue;
                idRiwayat[total] = Integer.parseInt(id);
                idTargetRiwayat[total] = Integer.parseInt(formatter.formatCellValue(row.getCell(1)));
                tanggalRiwayat[total] = LocalDate.parse(formatter.formatCellValue(row.getCell(2)));
                nominalRiwayat[total] = new BigDecimal(formatter.formatCellValue(row.getCell(3)));
                total++;
            }
        }
        return total;
    }
}
