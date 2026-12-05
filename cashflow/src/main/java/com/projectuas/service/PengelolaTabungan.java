package com.projectuas.service;

import com.projectuas.model.TargetTabungan;
import com.projectuas.model.RiwayatTabungan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PengelolaTabungan {

    private List<TargetTabungan> daftarTarget = new ArrayList<>();
    private List<RiwayatTabungan> riwayat = new ArrayList<>();

    public void tambahTarget(TargetTabungan target) {
        daftarTarget.add(target);
    }

    public List<TargetTabungan> getDaftarTarget() {
        return new ArrayList<>(daftarTarget);
    }

    public List<RiwayatTabungan> getRiwayat() {
        return new ArrayList<>(riwayat);
    }

    public void konfirmasiTabungan(
            int idTarget,
            BigDecimal nominal,
            LocalDate tanggal) {

        for (TargetTabungan target : daftarTarget) {

            if (target.getId() == idTarget) {

                target.tambahTabungan(nominal);

                RiwayatTabungan catatan =
                    new RiwayatTabungan(
                        riwayat.size() + 1,
                        idTarget,
                        tanggal,
                        nominal
                    );

                riwayat.add(catatan);

                return;
            }
        }

        throw new IllegalArgumentException(
            "Target tabungan tidak ditemukan"
        );
    }

    public BigDecimal hitungTotalTabungan() {
        BigDecimal total = BigDecimal.ZERO;

        for (TargetTabungan target : daftarTarget) {
            total = total.add(target.getTotalTerkumpul());
        }

        return total;
    }
}
