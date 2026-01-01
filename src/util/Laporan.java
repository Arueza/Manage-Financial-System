package util;

import java.util.List;
import model.Transaksi;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.PdfPTable;

import java.awt.Desktop;
import java.io.File;

public class Laporan {

    public static void cetakPDF(
            String path,
            List<Transaksi> listTransaksi,
            double saldo,
            double masuk,
            double keluar
    ) throws Exception {

        Document document = new Document();
        PdfWriter.getInstance(document, new java.io.FileOutputStream(path));
        document.open();

        // ===== JUDUL =====
        document.add(new Paragraph("LAPORAN KEUANGAN PRIBADI"));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Saldo Akhir        : Rp " + saldo));
        document.add(new Paragraph("Total Pemasukan    : Rp " + masuk));
        document.add(new Paragraph("Total Pengeluaran  : Rp " + keluar));
        document.add(new Paragraph(" "));

        // ===== TABEL =====
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);

        table.addCell("Tanggal");
        table.addCell("Keterangan");
        table.addCell("Kategori");
        table.addCell("Jenis");
        table.addCell("Jumlah");

        for (Transaksi t : listTransaksi) {
            table.addCell(t.getTanggal());
            table.addCell(t.getKeterangan());
            table.addCell(t.getKategori());
            table.addCell(t.getJenis());
            table.addCell("Rp " + t.getJumlah());
        }

        document.add(table);
        document.close();

        // ===== AUTO OPEN PDF =====
        File file = new File(path);
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(file);
        }
    }
}
