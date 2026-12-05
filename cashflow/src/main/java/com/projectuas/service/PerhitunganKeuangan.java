package com.projectuas.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PerhitunganKeuangan {

    public BigDecimal hitungSaldo(
            BigDecimal pemasukan,
            BigDecimal pengeluaran,
            BigDecimal tabungan) {

        return pemasukan
                .subtract(pengeluaran)
                .subtract(tabungan);
    }

    public BigDecimal hitungKekurangan(
            BigDecimal harga,
            BigDecimal tabungan) {

        return harga.subtract(tabungan)
                .max(BigDecimal.ZERO);
    }

    public long hitungEstimasiHari(
            BigDecimal kekurangan,
            BigDecimal targetHarian) {

        if (targetHarian == null ||
                targetHarian.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Target harian harus lebih dari 0"
            );
        }

        if (kekurangan.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }

        return kekurangan.divide(
                targetHarian,
                0,
                RoundingMode.CEILING
        ).longValue();
    }
}
