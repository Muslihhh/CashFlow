package com.projectuas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RiwayatTabungan {

    private int id;
    private int idTarget;
    private LocalDate tanggal;
    private BigDecimal nominal;

    public RiwayatTabungan(int id, int idTarget,
                           LocalDate tanggal, BigDecimal nominal) {

        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0");
        }

        this.id = id;
        this.idTarget = idTarget;
        this.tanggal = tanggal;
        this.nominal = nominal;
    }

    public int getId() {
        return id;
    }

    public int getIdTarget() {
        return idTarget;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public BigDecimal getNominal() {
        return nominal;
    }
}
