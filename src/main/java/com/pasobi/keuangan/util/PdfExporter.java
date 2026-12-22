package com.pasobi.keuangan.util;

import com.pasobi.keuangan.model.BiayaProduksi;
import com.pasobi.keuangan.model.PembelianBahanBaku;
import com.pasobi.keuangan.model.RingkasanKeuangan;
import com.pasobi.keuangan.model.TransaksiPemasukan;
import com.pasobi.keuangan.model.TransaksiPengeluaran;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Exporter laporan keuangan ke PDF ringkas, dibuat langsung dengan struktur PDF 1.4 standar
 * (tanpa pustaka eksternal), memakai font bawaan Helvetica &amp; Courier.
 * Cocok untuk dicetak atau dibagikan cepat sebagai ringkasan 1-2 halaman,
 * sedangkan rincian lengkap tetap tersedia lewat Export Excel (.xlsx).
 */
public final class PdfExporter {

    private static final float PAGE_W = 595f; // A4 portrait, points
    private static final float PAGE_H = 842f;
    private static final float MARGIN = 48f;
    private static final float BODY_SIZE = 9f;
    private static final float LEADING = 13f;
    private static final int MAX_LINES_PER_PAGE = (int) ((PAGE_H - MARGIN * 2) / LEADING) - 2;

    private PdfExporter() {
    }

    public static void exportLaporanKeuangan(
            File outputFile,
            LocalDate startDate,
            LocalDate endDate,
            RingkasanKeuangan ringkasan,
            List<TransaksiPemasukan> pemasukanList,
            List<TransaksiPengeluaran> pengeluaranList,
            List<PembelianBahanBaku> bahanBakuList,
            List<BiayaProduksi> produksiList) throws IOException {

        List<Line> lines = new ArrayList<>();
        lines.add(new Line("LAPORAN KEUANGAN - IKM ONDEL-ONDEL PASOBI", true, 13));
        lines.add(new Line("Periode: " + fmtPeriode(startDate, endDate), false, 10));
        lines.add(Line.blank());

        lines.add(new Line("RINGKASAN LABA RUGI", true, 11));
        lines.add(Line.blank());
        addRow(lines, "Komponen", "Jumlah Transaksi", "Total Nominal", 34, 18, 18);
        addRow(lines, dash(34), dash(18), dash(18), 34, 18, 18);
        addRow(lines, "(+) Total Pemasukan", String.valueOf(pemasukanList.size()),
                CurrencyFormatter.formatRupiah(ringkasan.getTotalPemasukan()), 34, 18, 18);
        addRow(lines, "(-) Pengeluaran Operasional", String.valueOf(pengeluaranList.size()),
                CurrencyFormatter.formatRupiah(ringkasan.getTotalPengeluaranOperasional()), 34, 18, 18);
        addRow(lines, "(-) Pembelian Bahan Baku", String.valueOf(bahanBakuList.size()),
                CurrencyFormatter.formatRupiah(ringkasan.getTotalPembelianBahanBaku()), 34, 18, 18);
        addRow(lines, "(-) Biaya Produksi", String.valueOf(produksiList.size()),
                CurrencyFormatter.formatRupiah(ringkasan.getTotalBiayaProduksi()), 34, 18, 18);
        addRow(lines, "TOTAL SELURUH BIAYA", String.valueOf(pengeluaranList.size() + bahanBakuList.size() + produksiList.size()),
                CurrencyFormatter.formatRupiah(ringkasan.getTotalSemuaPengeluaran()), 34, 18, 18);
        addRow(lines, dash(34), dash(18), dash(18), 34, 18, 18);
        addRow(lines, "(=) KEUNTUNGAN / LABA BERSIH", "-",
                CurrencyFormatter.formatRupiah(ringkasan.getKeuntunganBersih()), 34, 18, 18);
        lines.add(new Line("Margin Keuntungan: " + String.format("%.2f%%", ringkasan.getMarginPersen())
                + (ringkasan.getKeuntunganBersih() >= 0 ? "  (LABA)" : "  (RUGI)"), false, 9));
        lines.add(Line.blank());
        lines.add(Line.blank());

        lines.add(new Line("DETAIL PEMASUKAN", true, 11));
        lines.add(Line.blank());
        addRow6(lines, "ID", "Tanggal", "Produk / Kategori", "Pelanggan", "Qty", "Nominal", 8, 10, 22, 18, 5, 13);
        addRow6(lines, dash(8), dash(10), dash(22), dash(18), dash(5), dash(13), 8, 10, 22, 18, 5, 13);
        for (TransaksiPemasukan p : pemasukanList) {
            addRow6(lines, p.getId(), CurrencyFormatter.formatDate(p.getTanggal()), p.getKategori(),
                    p.getSumberPelanggan(), String.valueOf(p.getJumlah()),
                    CurrencyFormatter.formatRupiah(p.getNominal()), 8, 10, 22, 18, 5, 13);
        }
        if (pemasukanList.isEmpty()) {
            lines.add(new Line("(Belum ada data pemasukan pada periode ini)", false, 9));
        }
        lines.add(Line.blank());
        lines.add(Line.blank());

        lines.add(new Line("DETAIL PENGELUARAN OPERASIONAL", true, 11));
        lines.add(Line.blank());
        addRow5(lines, "ID", "Tanggal", "Kategori", "Penerima/Vendor", "Nominal", 8, 10, 20, 20, 13);
        addRow5(lines, dash(8), dash(10), dash(20), dash(20), dash(13), 8, 10, 20, 20, 13);
        for (TransaksiPengeluaran p : pengeluaranList) {
            addRow5(lines, p.getId(), CurrencyFormatter.formatDate(p.getTanggal()), p.getKategori(),
                    p.getPenerima(), CurrencyFormatter.formatRupiah(p.getNominal()), 8, 10, 20, 20, 13);
        }
        if (pengeluaranList.isEmpty()) {
            lines.add(new Line("(Belum ada data pengeluaran pada periode ini)", false, 9));
        }
        lines.add(Line.blank());
        lines.add(Line.blank());

        lines.add(new Line("DETAIL PEMBELIAN BAHAN BAKU", true, 11));
        lines.add(Line.blank());
        addRow6(lines, "ID", "Tanggal", "Nama Bahan", "Supplier", "Qty", "Total Harga", 8, 10, 18, 16, 10, 14);
        addRow6(lines, dash(8), dash(10), dash(18), dash(16), dash(10), dash(14), 8, 10, 18, 16, 10, 14);
        for (PembelianBahanBaku b : bahanBakuList) {
            addRow6(lines, b.getId(), CurrencyFormatter.formatDate(b.getTanggal()), b.getNamaBahan(),
                    b.getSupplier(), CurrencyFormatter.formatPlainNumber(b.getJumlah()) + " " + b.getSatuan(),
                    CurrencyFormatter.formatRupiah(b.getTotalHarga()), 8, 10, 18, 16, 10, 14);
        }
        if (bahanBakuList.isEmpty()) {
            lines.add(new Line("(Belum ada data pembelian bahan baku pada periode ini)", false, 9));
        }
        lines.add(Line.blank());
        lines.add(Line.blank());

        lines.add(new Line("DETAIL BIAYA PRODUKSI", true, 11));
        lines.add(Line.blank());
        addRow6(lines, "ID", "Tanggal", "Jenis Biaya", "Unit", "Total Biaya", "Penanggung Jawab", 8, 10, 22, 6, 13, 18);
        addRow6(lines, dash(8), dash(10), dash(22), dash(6), dash(13), dash(18), 8, 10, 22, 6, 13, 18);
        for (BiayaProduksi pr : produksiList) {
            addRow6(lines, pr.getId(), CurrencyFormatter.formatDate(pr.getTanggal()), pr.getJenisBiaya(),
                    String.valueOf(pr.getJumlahUnit()), CurrencyFormatter.formatRupiah(pr.getTotalBiaya()),
                    pr.getPenanggungJawab(), 8, 10, 22, 6, 13, 18);
        }
        if (produksiList.isEmpty()) {
            lines.add(new Line("(Belum ada data biaya produksi pada periode ini)", false, 9));
        }

        byte[] pdf = buildPdf(lines);
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(pdf);
        }
    }

    // ----- Helper: baris tabel monospace (Courier) -----

    private record Line(String text, boolean bold, float size) {
        static Line blank() {
            return new Line("", false, BODY_SIZE);
        }
    }

    private static void addRow(List<Line> lines, String a, String b, String c, int wa, int wb, int wc) {
        lines.add(new Line(pad(a, wa) + "  " + padLeft(b, wb) + "  " + padLeft(c, wc), false, BODY_SIZE));
    }

    private static void addRow5(List<Line> lines, String a, String b, String c, String d, String e,
                                 int wa, int wb, int wc, int wd, int we) {
        lines.add(new Line(pad(a, wa) + " " + pad(b, wb) + " " + pad(c, wc) + " " + pad(d, wd) + " " + padLeft(e, we),
                false, BODY_SIZE));
    }

    private static void addRow6(List<Line> lines, String a, String b, String c, String d, String e, String f,
                                 int wa, int wb, int wc, int wd, int we, int wf) {
        lines.add(new Line(pad(a, wa) + " " + pad(b, wb) + " " + pad(c, wc) + " " + pad(d, wd)
                + " " + padLeft(e, we) + " " + pad(f, wf), false, BODY_SIZE));
    }

    private static String pad(String s, int width) {
        String v = s == null ? "" : s;
        if (v.length() > width) {
            v = v.substring(0, Math.max(0, width - 1)) + ".";
        }
        return String.format("%-" + width + "s", v);
    }

    private static String padLeft(String s, int width) {
        String v = s == null ? "" : s;
        if (v.length() > width) {
            v = v.substring(0, width);
        }
        return String.format("%" + width + "s", v);
    }

    private static String dash(int width) {
        return "-".repeat(width);
    }

    private static String fmtPeriode(LocalDate start, LocalDate end) {
        if (start == null && end == null) {
            return "Semua Periode";
        }
        return CurrencyFormatter.formatDate(start) + " s/d " + CurrencyFormatter.formatDate(end);
    }

    // ----- PDF binary construction -----

    private static byte[] buildPdf(List<Line> allLines) throws IOException {
        List<List<Line>> pages = paginate(allLines);

        List<byte[]> objects = new ArrayList<>(); // index 0 unused, objects start at 1
        objects.add(new byte[0]);

        int catalogObj = objects.size();
        objects.add(null); // placeholder, filled after we know pages object number

        int pagesObj = objects.size();
        objects.add(null);

        int helveticaBoldObj = objects.size();
        objects.add(obj("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>"));

        int courierObj = objects.size();
        objects.add(obj("<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>"));

        List<Integer> pageObjNums = new ArrayList<>();
        List<Integer> contentObjNums = new ArrayList<>();

        for (List<Line> pageLines : pages) {
            String content = buildContentStream(pageLines);
            byte[] contentBytes = content.getBytes(StandardCharsets.ISO_8859_1);
            int contentObj = objects.size();
            objects.add(streamObj(contentBytes));
            contentObjNums.add(contentObj);

            int pageObj = objects.size();
            objects.add(null); // filled below once we know pageObj for parent ref
            pageObjNums.add(pageObj);
        }

        // Now fill page objects (parent = pagesObj)
        for (int i = 0; i < pageObjNums.size(); i++) {
            int pageObj = pageObjNums.get(i);
            int contentObj = contentObjNums.get(i);
            String dict = "<< /Type /Page /Parent " + pagesObj + " 0 R "
                    + "/MediaBox [0 0 " + (int) PAGE_W + " " + (int) PAGE_H + "] "
                    + "/Resources << /Font << /FBold " + helveticaBoldObj + " 0 R /FMono " + courierObj + " 0 R >> >> "
                    + "/Contents " + contentObj + " 0 R >>";
            objects.set(pageObj, obj(dict));
        }

        StringBuilder kids = new StringBuilder();
        for (int n : pageObjNums) {
            kids.append(n).append(" 0 R ");
        }
        objects.set(pagesObj, obj("<< /Type /Pages /Kids [" + kids.toString().trim() + "] /Count " + pageObjNums.size() + " >>"));
        objects.set(catalogObj, obj("<< /Type /Catalog /Pages " + pagesObj + " 0 R >>"));

        return assemble(objects);
    }

    private static List<List<Line>> paginate(List<Line> lines) {
        List<List<Line>> pages = new ArrayList<>();
        List<Line> current = new ArrayList<>();
        for (Line l : lines) {
            if (current.size() >= MAX_LINES_PER_PAGE) {
                pages.add(current);
                current = new ArrayList<>();
            }
            current.add(l);
        }
        if (!current.isEmpty() || pages.isEmpty()) {
            pages.add(current);
        }
        return pages;
    }

    private static String buildContentStream(List<Line> lines) {
        StringBuilder sb = new StringBuilder();
        float y = PAGE_H - MARGIN;
        for (Line line : lines) {
            String font = line.bold() ? "/FBold" : "/FMono";
            sb.append("BT ").append(font).append(' ').append(fmt(line.size())).append(" Tf ")
                    .append(fmt(MARGIN)).append(' ').append(fmt(y)).append(" Td (")
                    .append(escape(line.text())).append(") Tj ET\n");
            y -= LEADING;
        }
        return sb.toString();
    }

    private static String fmt(float v) {
        if (v == (long) v) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v);
    }

    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '(' || c == ')' || c == '\\') {
                sb.append('\\');
            }
            if (c > 255) {
                sb.append('?');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static byte[] obj(String dict) {
        return dict.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static byte[] streamObj(byte[] content) {
        String header = "<< /Length " + content.length + " >>\nstream\n";
        String footer = "\nendstream";
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            bos.write(header.getBytes(StandardCharsets.ISO_8859_1));
            bos.write(content);
            bos.write(footer.getBytes(StandardCharsets.ISO_8859_1));
        } catch (IOException ignored) {
        }
        return bos.toByteArray();
    }

    private static byte[] assemble(List<byte[]> objects) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        offsets.add(0); // object 0 unused

        out.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));

        for (int i = 1; i < objects.size(); i++) {
            offsets.add(out.size());
            out.write((i + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
            out.write(objects.get(i));
            out.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
        }

        int xrefStart = out.size();
        int count = objects.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(count).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int i = 1; i < count; i++) {
            xref.append(String.format("%010d 00000 n \n", offsets.get(i)));
        }
        out.write(xref.toString().getBytes(StandardCharsets.ISO_8859_1));

        out.write(("trailer\n<< /Size " + count + " /Root 1 0 R >>\nstartxref\n" + xrefStart + "\n%%EOF")
                .getBytes(StandardCharsets.ISO_8859_1));

        return out.toByteArray();
    }
}
