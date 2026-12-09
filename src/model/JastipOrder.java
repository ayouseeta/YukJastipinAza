package model;

public class JastipOrder {
    private final String kodeOrder;
    private String namaPembeli;
    private String noWa;
    private String namaBarang;
    private long hargaSatuan;
    private int qty;
    private long feeJastip;
    private long dpAwal;
    private String statusOrder;
    private String resiLokal;

    public JastipOrder(String kodeOrder, String namaPembeli, String noWa,
                       String namaBarang, long hargaSatuan, int qty, long feeJastip,
                       long dpAwal, String statusOrder, String resiLokal) {
        this.kodeOrder = kodeOrder;
        this.namaPembeli = bersihkanTeksCsv(namaPembeli);
        this.noWa = formatNomorWa(noWa);
        this.namaBarang = bersihkanTeksCsv(namaBarang);
        this.hargaSatuan = hargaSatuan;
        this.qty = qty;
        this.feeJastip = feeJastip;
        this.dpAwal = dpAwal;
        this.statusOrder = bersihkanTeksCsv(statusOrder);
        this.resiLokal = (resiLokal == null || resiLokal.trim().isEmpty()) ? "-" : bersihkanTeksCsv(resiLokal);
    }

    // membersihkan koma & baris baru
    private String bersihkanTeksCsv(String teks) {
        if (teks == null) return "";
        return teks.trim().replace(",", " ").replace("\n", " ").replace("\r", " ");
    }

    // nomor wa pembeli
    public static String formatNomorWa(String nomor) {
        if (nomor == null) return "";
        String angkaSaja = nomor.trim().replaceAll("[^0-9]", "");
        if (angkaSaja.startsWith("0")) {
            return "62" + angkaSaja.substring(1);
        }
        return angkaSaja;
    }

    // biaya dan status pembayaran
    public long getSubtotalBarang() {
        return hargaSatuan * qty;
    }

    public long getTotalTagihan() {
        return getSubtotalBarang() + feeJastip;
    }

    public long getSisaPembayaran() {
        return Math.max(0, getTotalTagihan() - dpAwal);
    }

    public String getStatusPembayaran() {
        if (dpAwal <= 0) {
            return "Belum Bayar";
        } else if (getSisaPembayaran() > 0) {
            return "DP";
        } else {
            return "Lunas";
        }
    }

    // getter dan setter
    public String getKodeOrder() { return kodeOrder; }

    public String getNamaPembeli() { return namaPembeli; }
    public void setNamaPembeli(String namaPembeli) { this.namaPembeli = bersihkanTeksCsv(namaPembeli); }

    public String getNoWa() { return noWa; }
    public void setNoWa(String noWa) { this.noWa = formatNomorWa(noWa); }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = bersihkanTeksCsv(namaBarang); }

    public long getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(long hargaSatuan) { this.hargaSatuan = hargaSatuan; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public long getFeeJastip() { return feeJastip; }
    public void setFeeJastip(long feeJastip) { this.feeJastip = feeJastip; }

    public long getDpAwal() { return dpAwal; }
    public void setDpAwal(long dpAwal) { this.dpAwal = dpAwal; }

    public String getStatusOrder() { return statusOrder; }
    public void setStatusOrder(String statusOrder) { this.statusOrder = bersihkanTeksCsv(statusOrder); }

    public String getResiLokal() { return resiLokal; }
    public void setResiLokal(String resiLokal) {
        this.resiLokal = (resiLokal == null || resiLokal.trim().isEmpty()) ? "-" : bersihkanTeksCsv(resiLokal);
    }

    public String toCsvLine() {
        return String.join(",",
                kodeOrder, namaPembeli, noWa, namaBarang,
                String.valueOf(hargaSatuan), String.valueOf(qty),
                String.valueOf(feeJastip), String.valueOf(dpAwal),
                statusOrder, resiLokal
        );
    }

    // mengubah satu baris CSV menjadi objek JastipOrder
    public static JastipOrder fromCsvLine(String line) {
        String[] d = line.split(",");
        if (d.length != 10) {
            throw new IllegalArgumentException("Format baris CSV tidak sesuai (harus 10 kolom): " + line);
        }
        return new JastipOrder(
                d[0].trim(),
                d[1].trim(),
                d[2].trim(),
                d[3].trim(),
                Long.parseLong(d[4].trim()),
                Integer.parseInt(d[5].trim()),
                Long.parseLong(d[6].trim()),
                Long.parseLong(d[7].trim()),
                d[8].trim(),
                d[9].trim()
        );
    }
}
