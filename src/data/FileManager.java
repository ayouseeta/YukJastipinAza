package data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.JastipOrder;

public class FileManager {
    private static final String CSV_HEADER =
            "Kode,Pembeli,NoWA,Barang,HargaSatuan,Qty,FeeJastip,DpAwal,StatusOrder,ResiLokal";

    public void simpanKeCsv(String filePath, List<JastipOrder> daftarOrder) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (JastipOrder order : daftarOrder) {
                writer.write(order.toCsvLine());
                writer.newLine();
            }
        }
    }

    public List<JastipOrder> muatDariCsv(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            return null;
        }

        List<JastipOrder> hasil = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Lewati baris header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                hasil.add(JastipOrder.fromCsvLine(line));
            }
        }
        return hasil;
    }
}
