package data;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.JastipOrder;
import utils.ValidationException;

public class OrderManager {
    private final ArrayList<JastipOrder> daftarOrder;
    private final FileManager fileManager;
    private int counterId;
    private int counterResi;

    private static final NumberFormat FORMAT_RP;

    static {
        FORMAT_RP = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        FORMAT_RP.setMaximumFractionDigits(0);
    }

    public OrderManager() {
        this.daftarOrder = new ArrayList<>();
        this.fileManager = new FileManager();
        this.counterId = 1;
        this.counterResi = 101;
    }

    // membuat kode order unik (YJA + 3 huruf inisial pembeli + nomor urut)
    private String generateKodeOrder(String namaPembeli) {
        String hurufSaja = namaPembeli.trim().replaceAll("[^a-zA-Z]", "").toUpperCase();
        String inisial;
        if (hurufSaja.length() >= 3) {
            inisial = hurufSaja.substring(0, 3);
        } else {
            StringBuilder sb = new StringBuilder(hurufSaja);
            while (sb.length() < 3) sb.append("X");
            inisial = sb.toString();
        }
        return String.format("YJA-%s-%03d", inisial, counterId++);
    }

    // membuat nomor resi otomatis 
    public String generateResiOtomatis() {
        String tahunBulan = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMM"));
        return String.format("RESI-YJA-%s-%03d", tahunBulan, counterResi++);
    }

    // menentukan status memasuki tahap pengiriman yang memerlukan resi otomatis
    public static boolean butuhResiOtomatis(String statusOrder) {
        if (statusOrder == null) return false;
        return statusOrder.equalsIgnoreCase("Siap Dikirim")
                || statusOrder.equalsIgnoreCase("Dikirim")
                || statusOrder.equalsIgnoreCase("Sampai");
    }

    // ValidationException bila input melanggar aturan
    private void validasiInput(String pembeli, String noWa, String barang,
                               long hargaSatuan, int qty, long fee, long dpAwal) throws ValidationException {
        if (pembeli == null || pembeli.trim().isEmpty()) {
            throw new ValidationException("Nama pembeli wajib diisi.");
        }
        if (JastipOrder.formatNomorWa(noWa).length() < 10) {
            throw new ValidationException("Nomor WhatsApp minimal 10 digit angka.");
        }
        if (barang == null || barang.trim().isEmpty()) {
            throw new ValidationException("Nama barang wajib diisi.");
        }
        if (hargaSatuan <= 0) {
            throw new ValidationException("Harga satuan barang harus lebih dari Rp0.");
        }
        if (qty <= 0) {
            throw new ValidationException("Jumlah barang minimal 1.");
        }
        if (fee < 0 || dpAwal < 0) {
            throw new ValidationException("Fee jastip dan DP tidak boleh bernilai negatif.");
        }
        long totalTagihan = (hargaSatuan * qty) + fee;
        if (dpAwal > totalTagihan) {
            throw new ValidationException("DP Awal tidak boleh melebihi Total Tagihan!");
        }
    }

    // --- OPERASI CRUD (Create, Read, Update, Delete) ---
    public JastipOrder tambahOrder(String pembeli, String noWa, String barang, long hargaSatuan, int qty, long fee, long dpAwal, String statusOrder, String resiLokal) throws ValidationException {
        validasiInput(pembeli, noWa, barang, hargaSatuan, qty, fee, dpAwal);

        String resiFinal = (resiLokal == null) ? "-" : resiLokal.trim();
        if (butuhResiOtomatis(statusOrder) && (resiFinal.isEmpty() || resiFinal.equals("-"))) {
            resiFinal = generateResiOtomatis();
        } else if (!butuhResiOtomatis(statusOrder)) {
            resiFinal = "-";
        }

        String kode = generateKodeOrder(pembeli);
        JastipOrder baru = new JastipOrder(kode, pembeli, noWa, barang,
                hargaSatuan, qty, fee, dpAwal, statusOrder, resiFinal);
        daftarOrder.add(baru);
        return baru;
    }

    public List<JastipOrder> getSemuaOrder() {
        return new ArrayList<>(daftarOrder);
    }

    public JastipOrder getOrderByKode(String kodeOrder) {
        for (JastipOrder o : daftarOrder) {
            if (o.getKodeOrder().equals(kodeOrder)) return o;
        }
        return null;
    }

    // pencarian case-insensitive menggunakan .toLowerCase() dan .contains()
    public List<JastipOrder> cariOrder(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getSemuaOrder();
        }
        String k = keyword.trim().toLowerCase();
        List<JastipOrder> hasil = new ArrayList<>();
        for (JastipOrder o : daftarOrder) {
            boolean cocok = o.getKodeOrder().toLowerCase().contains(k)
                    || o.getNamaPembeli().toLowerCase().contains(k)
                    || o.getNamaBarang().toLowerCase().contains(k)
                    || o.getStatusOrder().toLowerCase().contains(k)
                    || o.getStatusPembayaran().toLowerCase().contains(k)
                    || o.getResiLokal().toLowerCase().contains(k);
            if (cocok) hasil.add(o);
        }
        return hasil;
    }

    public void updateOrder(String kodeOrder, String pembeli, String noWa, String barang, long hargaSatuan, int qty, long fee, long dpAwal, String statusOrder, String resiLokal) throws ValidationException {
        validasiInput(pembeli, noWa, barang, hargaSatuan, qty, fee, dpAwal);
        JastipOrder target = getOrderByKode(kodeOrder);
        if (target == null) {
            throw new ValidationException("Pesanan dengan kode " + kodeOrder + " tidak ditemukan.");
        }

        String resiFinal = (resiLokal == null) ? "-" : resiLokal.trim();
        if (butuhResiOtomatis(statusOrder) && (resiFinal.isEmpty() || resiFinal.equals("-"))) {
            resiFinal = generateResiOtomatis();
        } else if (!butuhResiOtomatis(statusOrder)) {
            resiFinal = "-";
        }

        target.setNamaPembeli(pembeli);
        target.setNoWa(noWa);
        target.setNamaBarang(barang);
        target.setHargaSatuan(hargaSatuan);
        target.setQty(qty);
        target.setFeeJastip(fee);
        target.setDpAwal(dpAwal);
        target.setStatusOrder(statusOrder);
        target.setResiLokal(resiFinal);
    }

    public void hapusOrder(String kodeOrder) throws ValidationException {
        JastipOrder target = getOrderByKode(kodeOrder);
        if (target == null) {
            throw new ValidationException("Pilih pesanan yang valid terlebih dahulu.");
        }
        daftarOrder.remove(target);
    }

    // pelunasan dan pengiriman barang
    public void lunasiOrder(String kodeOrder) {
        JastipOrder target = getOrderByKode(kodeOrder);
        if (target != null) {
            target.setDpAwal(target.getTotalTagihan());
        }
    }

    public String tandaiSiapDikirim(String kodeOrder) {
        JastipOrder target = getOrderByKode(kodeOrder);
        if (target == null) return "-";
        target.setStatusOrder("Siap Dikirim");
        if (target.getResiLokal().equals("-")) {
            target.setResiLokal(generateResiOtomatis());
        }
        return target.getResiLokal();
    }

    public void tandaiDikirim(String kodeOrder, String resiLokal) {
        JastipOrder target = getOrderByKode(kodeOrder);
        if (target != null) {
            target.setStatusOrder("Dikirim");
            if (resiLokal != null && !resiLokal.trim().isEmpty() && !resiLokal.trim().equals("-")) {
                target.setResiLokal(resiLokal);
            } else if (target.getResiLokal().equals("-")) {
                target.setResiLokal(generateResiOtomatis());
            }
        }
    }

    public void tandaiSampai(String kodeOrder) {
        JastipOrder target = getOrderByKode(kodeOrder);
        if (target != null) {
            target.setStatusOrder("Sampai");
            if (target.getResiLokal().equals("-")) {
                target.setResiLokal(generateResiOtomatis());
            }
        }
    }

    // template pesan otomatis
    public String buatPesanWhatsApp(JastipOrder o) {
        String barangInfo = o.getNamaBarang() + " (" + o.getQty() + " pcs)";
        String status = o.getStatusOrder();

        if (status.equalsIgnoreCase("Sampai")) {
            return "Halo Kak *" + o.getNamaPembeli() + "*! Terima kasih ya, pesanan jastip *" + barangInfo
                    + "* (Resi: *" + o.getResiLokal() + "*) telah *SAMPAI* di tujuan. "
                    + "Semoga suka dengan barangnya! Ditunggu titipan selanjutnya di *Yuk Jastipin Aza* ya Kak!";
        }

        if (status.equalsIgnoreCase("Dikirim")) {
            return "Halo Kak *" + o.getNamaPembeli() + "*! Kabar baik, paket jastip *" + barangInfo
                    + "* kamu sudah *DIKIRIM* hari ini dengan nomor resi *" + o.getResiLokal() + "*. "
                    + "Silakan ditunggu paketnya sampai di tujuan ya Kak. Terima kasih sudah belanja di *Yuk Jastipin Aza*!";
        }

        if (o.getSisaPembayaran() == 0) {
            String infoTambahan = status.equalsIgnoreCase("Siap Dikirim")
                    ? "Pesananmu sudah *SIAP DIKIRIM* dengan nomor resi *" + o.getResiLokal() + "* dan segera kami serahkan ke kurir ya Kak!"
                    : "Pesananmu sedang kami proses (*Dibeli di LN*) dan akan segera kami kabari begitu siap dikirim ya Kak!";
            return "Halo Kak *" + o.getNamaPembeli() + "*, terima kasih sudah melakukan pembayaran penuh (*LUNAS* "
                    + FORMAT_RP.format(o.getTotalTagihan()) + ") untuk pesanan *" + barangInfo + "*. "
                    + infoTambahan;
        }

        String pembuka = status.equalsIgnoreCase("Siap Dikirim")
                ? "pesanan jastip *" + barangInfo + "* kamu sudah *SIAP DIKIRIM* (Resi: *" + o.getResiLokal() + "*)!"
                : "pengingat untuk pesanan jastip *" + barangInfo + "* kamu (Status: *" + status + "*).";

        return "Halo Kak *" + o.getNamaPembeli() + "*, " + pembuka + "\n"
                + "Total Tagihan: " + FORMAT_RP.format(o.getTotalTagihan()) + "\n"
                + "Sudah DP: " + FORMAT_RP.format(o.getDpAwal()) + "\n"
                + "*Sisa Pelunasan: " + FORMAT_RP.format(o.getSisaPembayaran()) + "*\n\n"
                + "Mohon konfirmasi pelunasannya ya Kak agar paket bisa langsung kami kirim. Terima kasih!";
    }

    // keuangan
    public long getTotalOmzet() {
        long total = 0;
        for (JastipOrder o : daftarOrder) total += o.getTotalTagihan();
        return total;
    }

    public long getTotalSisaTagihan() {
        long total = 0;
        for (JastipOrder o : daftarOrder) total += o.getSisaPembayaran();
        return total;
    }

    public long getTotalEstimasiProfit() {
        long total = 0;
        for (JastipOrder o : daftarOrder) total += o.getFeeJastip();
        return total;
    }

    // simpan ke file csv
    public void simpanKeCsv(String filePath) throws IOException {
        fileManager.simpanKeCsv(filePath, daftarOrder);
    }

    public boolean muatDariCsv(String filePath) throws IOException {
        List<JastipOrder> dimuat = fileManager.muatDariCsv(filePath);
        if (dimuat == null) return false;

        daftarOrder.clear();
        counterId = 1;
        counterResi = 101;
        for (JastipOrder o : dimuat) {
            daftarOrder.add(o);
            sinkronkanCounter(o);
        }
        return true;
    }

    private void sinkronkanCounter(JastipOrder o) {
        String[] bagianKode = o.getKodeOrder().split("-");
        if (bagianKode.length == 3) {
            try {
                int nomor = Integer.parseInt(bagianKode[2]);
                if (nomor >= counterId) counterId = nomor + 1;
            } catch (NumberFormatException ignored) {
            }
        }

        String[] bagianResi = o.getResiLokal().split("-");
        if (bagianResi.length == 4) {
            try {
                int nomorResi = Integer.parseInt(bagianResi[3]);
                if (nomorResi >= counterResi) counterResi = nomorResi + 1;
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public void isiDataContohAwal() {
        try {
            tambahOrder("Nadia Putri", "081234567890", "Biore UV Aqua Rich Sunscreen",
                    145000, 2, 43500, 170000, "Siap Dikirim", "-");
            tambahOrder("Sarah Amalia", "085711223344", "Rom&nd Juicy Lasting Tint",
                    135000, 3, 60750, 465750, "Dibeli di LN", "-");
            tambahOrder("Clarissa Wijaya", "082199887766", "Gentle Woman Dumpling Bag",
                    420000, 1, 63000, 483000, "Dikirim", "-");
        } catch (ValidationException ignored) {
        }
    }
}
