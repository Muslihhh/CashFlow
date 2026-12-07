package com.projectuas.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TargetTabungan {

    private int id;
    private String namaBarang;
    private BigDecimal harga;
    private BigDecimal targetHarian;
    private BigDecimal totalTerkumpul;

    public TargetTabungan(int id, String namaBarang,
                          BigDecimal harga, BigDecimal targetHarian) {

        if (harga == null || harga.compareTo(BigDecimal.ZERO) <= 0
                || targetHarian == null
                || targetHarian.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga dan target harian harus lebih dari 0");
        }

        this.id = id;
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.targetHarian = targetHarian;
        this.totalTerkumpul = BigDecimal.ZERO;
    }

    public int getId() {
        return id;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public BigDecimal getTargetHarian() {
        return targetHarian;
    }

    public BigDecimal getTotalTerkumpul() {
        return totalTerkumpul;
    }

    public void setTotalTerkumpul(BigDecimal totalTerkumpul) {
        if (totalTerkumpul != null && totalTerkumpul.compareTo(BigDecimal.ZERO) >= 0) {
            this.totalTerkumpul = totalTerkumpul;
        }
    }

    public void tambahTabungan(BigDecimal nominal) {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Tabungan harus lebih dari 0");
        }

        totalTerkumpul = totalTerkumpul.add(nominal);
    }

    public void tarikTabungan(BigDecimal nominal) {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal penarikan harus lebih dari 0");
        }
        if (nominal.compareTo(totalTerkumpul) > 0) {
            throw new IllegalArgumentException("Saldo tabungan pada target ini tidak mencukupi");
        }

        totalTerkumpul = totalTerkumpul.subtract(nominal);
    }

    public BigDecimal getKekurangan() {
        BigDecimal kekurangan = harga.subtract(totalTerkumpul);

        return kekurangan.max(BigDecimal.ZERO);
    }

    public BigDecimal getPersentase() {
        BigDecimal persentase = totalTerkumpul
                .multiply(BigDecimal.valueOf(100))
                .divide(harga, 2, RoundingMode.HALF_UP);

        return persentase.min(BigDecimal.valueOf(100));
    }
}