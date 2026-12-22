package com.pasobi.keuangan.util;

import com.pasobi.keuangan.model.BiayaProduksi;
import com.pasobi.keuangan.model.PembelianBahanBaku;
import com.pasobi.keuangan.model.RingkasanKeuangan;
import com.pasobi.keuangan.model.TransaksiPemasukan;
import com.pasobi.keuangan.model.TransaksiPengeluaran;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Exporter laporan keuangan ke format Excel (.xlsx) OOXML asli (multi-sheet)
 * menggunakan pustaka standar Java (tanpa ketergantungan library eksternal).
 */
public final class ExcelExporter {

    private ExcelExporter() {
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

        List<SheetData> sheets = new ArrayList<>();
        sheets.add(buildSummarySheet(startDate, endDate, ringkasan,
                pemasukanList.size(), pengeluaranList.size(), bahanBakuList.size(), produksiList.size()));
        sheets.add(buildPemasukanSheet(pemasukanList));
        sheets.add(buildPengeluaranSheet(pengeluaranList));
        sheets.add(buildBahanBakuSheet(bahanBakuList));
        sheets.add(buildProduksiSheet(produksiList));

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outputFile))) {
            writeZipEntry(zos, "[Content_Types].xml", buildContentTypesXml(sheets.size()));
            writeZipEntry(zos, "_rels/.rels", buildRootRelsXml());
            writeZipEntry(zos, "xl/workbook.xml", buildWorkbookXml(sheets));
            writeZipEntry(zos, "xl/_rels/workbook.xml.rels", buildWorkbookRelsXml(sheets.size()));
            writeZipEntry(zos, "xl/styles.xml", buildStylesXml());

            for (int i = 0; i < sheets.size(); i++) {
                writeZipEntry(zos, "xl/worksheets/sheet" + (i + 1) + ".xml", buildWorksheetXml(sheets.get(i)));
            }
        }
    }

    private static SheetData buildSummarySheet(LocalDate start, LocalDate end, RingkasanKeuangan r,
                                             int cntMasuk, int cntKeluar, int cntBahan, int cntProd) {
        SheetData s = new SheetData("Ringkasan Laba Rugi", new double[]{38, 22, 24});
        String periodeText = (start == null && end == null)
                ? "Semua Periode"
                : CurrencyFormatter.formatDate(start) + " s/d " + CurrencyFormatter.formatDate(end);

        s.addRow(RowData.of(CellData.str("LAPORAN KEUANGAN IKM ONDEL-ONDEL PASOBI", 1)));
        s.addRow(RowData.of(CellData.str("Periode Laporan: " + periodeText, 2)));
        s.addRow(RowData.empty());

        s.addRow(RowData.of(
                CellData.str("Komponen Keuangan", 3),
                CellData.str("Jumlah Transaksi", 3),
                CellData.str("Nominal (Rp)", 3)
        ));
        s.addRow(RowData.of(
                CellData.str("Total Pemasukan", 4),
                CellData.num(cntMasuk, 4),
                CellData.num(r.getTotalPemasukan(), 5)
        ));
        s.addRow(RowData.of(
                CellData.str("Pengeluaran Operasional", 4),
                CellData.num(cntKeluar, 4),
                CellData.num(r.getTotalPengeluaranOperasional(), 5)
        ));
        s.addRow(RowData.of(
                CellData.str("Pembelian Bahan Baku", 4),
                CellData.num(cntBahan, 4),
                CellData.num(r.getTotalPembelianBahanBaku(), 5)
        ));
        s.addRow(RowData.of(
                CellData.str("Biaya Produksi", 4),
                CellData.num(cntProd, 4),
                CellData.num(r.getTotalBiayaProduksi(), 5)
        ));
        s.addRow(RowData.of(
                CellData.str("Total Seluruh Pengeluaran & Biaya", 6),
                CellData.num(cntKeluar + cntBahan + cntProd, 6),
                CellData.num(r.getTotalSemuaPengeluaran(), 6)
        ));
        s.addRow(RowData.of(
                CellData.str("Keuntungan / Laba Bersih", 6),
                CellData.str(r.getKeuntunganBersih() >= 0 ? "LABA" : "RUGI", 6),
                CellData.num(r.getKeuntunganBersih(), 6)
        ));
        s.addRow(RowData.of(
                CellData.str("Margin Keuntungan (%)", 4),
                CellData.str("-", 4),
                CellData.num(r.getMarginPersen(), 7)
        ));
        return s;
    }

    private static SheetData buildPemasukanSheet(List<TransaksiPemasukan> list) {
        SheetData s = new SheetData("Pemasukan", new double[]{12, 14, 24, 26, 10, 18, 16, 30});
        s.addRow(RowData.of(CellData.str("DATA PENCATATAN PEMASUKAN - ONDEL-ONDEL PASOBI", 1)));
        s.addRow(RowData.empty());
        s.addRow(RowData.of(
                CellData.str("ID", 3), CellData.str("Tanggal", 3), CellData.str("Kategori", 3),
                CellData.str("Pelanggan / Sumber", 3), CellData.str("Qty", 3),
                CellData.str("Nominal (Rp)", 3), CellData.str("Metode", 3), CellData.str("Keterangan", 3)
        ));
        double total = 0;
        for (TransaksiPemasukan p : list) {
            total += p.getNominal();
            s.addRow(RowData.of(
                    CellData.str(p.getId(), 4),
                    CellData.str(CurrencyFormatter.formatDate(p.getTanggal()), 4),
                    CellData.str(p.getKategori(), 4),
                    CellData.str(p.getSumberPelanggan(), 4),
                    CellData.num(p.getJumlah(), 4),
                    CellData.num(p.getNominal(), 5),
                    CellData.str(p.getMetodePembayaran(), 4),
                    CellData.str(p.getKeterangan(), 4)
            ));
        }
        s.addRow(RowData.of(
                CellData.str("TOTAL PEMASUKAN", 6), CellData.str("", 6), CellData.str("", 6),
                CellData.str("", 6), CellData.str("", 6), CellData.num(total, 6),
                CellData.str("", 6), CellData.str("", 6)
        ));
        return s;
    }

    private static SheetData buildPengeluaranSheet(List<TransaksiPengeluaran> list) {
        SheetData s = new SheetData("Pengeluaran Umum", new double[]{12, 14, 24, 26, 18, 16, 32});
        s.addRow(RowData.of(CellData.str("DATA PENGELUARAN OPERASIONAL - ONDEL-ONDEL PASOBI", 1)));
        s.addRow(RowData.empty());
        s.addRow(RowData.of(
                CellData.str("ID", 3), CellData.str("Tanggal", 3), CellData.str("Kategori", 3),
                CellData.str("Penerima / Vendor", 3), CellData.str("Nominal (Rp)", 3),
                CellData.str("Metode", 3), CellData.str("Keterangan", 3)
        ));
        double total = 0;
        for (TransaksiPengeluaran p : list) {
            total += p.getNominal();
            s.addRow(RowData.of(
                    CellData.str(p.getId(), 4),
                    CellData.str(CurrencyFormatter.formatDate(p.getTanggal()), 4),
                    CellData.str(p.getKategori(), 4),
                    CellData.str(p.getPenerima(), 4),
                    CellData.num(p.getNominal(), 5),
                    CellData.str(p.getMetodePembayaran(), 4),
                    CellData.str(p.getKeterangan(), 4)
            ));
        }
        s.addRow(RowData.of(
                CellData.str("TOTAL PENGELUARAN", 6), CellData.str("", 6), CellData.str("", 6),
                CellData.str("", 6), CellData.num(total, 6), CellData.str("", 6), CellData.str("", 6)
        ));
        return s;
    }

    private static SheetData buildBahanBakuSheet(List<PembelianBahanBaku> list) {
        SheetData s = new SheetData("Pembelian Bahan Baku", new double[]{12, 14, 26, 24, 10, 12, 16, 18, 28});
        s.addRow(RowData.of(CellData.str("DATA PEMBELIAN BAHAN BAKU - ONDEL-ONDEL PASOBI", 1)));
        s.addRow(RowData.empty());
        s.addRow(RowData.of(
                CellData.str("ID", 3), CellData.str("Tanggal", 3), CellData.str("Nama Bahan", 3),
                CellData.str("Supplier", 3), CellData.str("Qty", 3), CellData.str("Satuan", 3),
                CellData.str("Harga Satuan", 3), CellData.str("Total Harga", 3), CellData.str("Keterangan", 3)
        ));
        double total = 0;
        for (PembelianBahanBaku b : list) {
            total += b.getTotalHarga();
            s.addRow(RowData.of(
                    CellData.str(b.getId(), 4),
                    CellData.str(CurrencyFormatter.formatDate(b.getTanggal()), 4),
                    CellData.str(b.getNamaBahan(), 4),
                    CellData.str(b.getSupplier(), 4),
                    CellData.num(b.getJumlah(), 4),
                    CellData.str(b.getSatuan(), 4),
                    CellData.num(b.getHargaSatuan(), 5),
                    CellData.num(b.getTotalHarga(), 5),
                    CellData.str(b.getKeterangan(), 4)
            ));
        }
        s.addRow(RowData.of(
                CellData.str("TOTAL BAHAN BAKU", 6), CellData.str("", 6), CellData.str("", 6),
                CellData.str("", 6), CellData.str("", 6), CellData.str("", 6),
                CellData.str("", 6), CellData.num(total, 6), CellData.str("", 6)
        ));
        return s;
    }

    private static SheetData buildProduksiSheet(List<BiayaProduksi> list) {
        SheetData s = new SheetData("Biaya Produksi", new double[]{12, 14, 22, 10, 18, 18, 18, 28});
        s.addRow(RowData.of(CellData.str("DATA BIAYA PRODUKSI - ONDEL-ONDEL PASOBI", 1)));
        s.addRow(RowData.empty());
        s.addRow(RowData.of(
                CellData.str("ID", 3), CellData.str("Tanggal", 3),
                CellData.str("Jenis Biaya", 3), CellData.str("Unit", 3), CellData.str("Total Biaya", 3),
                CellData.str("Biaya / Unit", 3), CellData.str("Penanggung Jawab", 3), CellData.str("Catatan", 3)
        ));
        double total = 0;
        for (BiayaProduksi p : list) {
            total += p.getTotalBiaya();
            s.addRow(RowData.of(
                    CellData.str(p.getId(), 4),
                    CellData.str(CurrencyFormatter.formatDate(p.getTanggal()), 4),
                    CellData.str(p.getJenisBiaya(), 4),
                    CellData.num(p.getJumlahUnit(), 4),
                    CellData.num(p.getTotalBiaya(), 5),
                    CellData.num(p.getBiayaPerUnit(), 5),
                    CellData.str(p.getPenanggungJawab(), 4),
                    CellData.str(p.getCatatan(), 4)
            ));
        }
        s.addRow(RowData.of(
                CellData.str("TOTAL BIAYA PRODUKSI", 6), CellData.str("", 6),
                CellData.str("", 6), CellData.str("", 6), CellData.num(total, 6),
                CellData.str("", 6), CellData.str("", 6), CellData.str("", 6)
        ));
        return s;
    }

    // --- OOXML Builders ---

    private static void writeZipEntry(ZipOutputStream zos, String path, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(path));
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private static String buildContentTypesXml(int sheetCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
        sb.append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">\n");
        sb.append("  <Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>\n");
        sb.append("  <Default Extension=\"xml\" ContentType=\"application/xml\"/>\n");
        sb.append("  <Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>\n");
        sb.append("  <Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>\n");
        for (int i = 1; i <= sheetCount; i++) {
            sb.append("  <Override PartName=\"/xl/worksheets/sheet").append(i)
              .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>\n");
        }
        sb.append("</Types>");
        return sb.toString();
    }

    private static String buildRootRelsXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n"
                + "  <Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>\n"
                + "</Relationships>";
    }

    private static String buildWorkbookXml(List<SheetData> sheets) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
        sb.append("<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" ");
        sb.append("xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">\n");
        sb.append("  <sheets>\n");
        for (int i = 0; i < sheets.size(); i++) {
            sb.append("    <sheet name=\"").append(escapeXml(sheets.get(i).name))
              .append("\" sheetId=\"").append(i + 1)
              .append("\" r:id=\"rId").append(i + 1).append("\"/>\n");
        }
        sb.append("  </sheets>\n</workbook>");
        return sb.toString();
    }

    private static String buildWorkbookRelsXml(int sheetCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
        sb.append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n");
        for (int i = 1; i <= sheetCount; i++) {
            sb.append("  <Relationship Id=\"rId").append(i)
              .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
              .append(i).append(".xml\"/>\n");
        }
        sb.append("  <Relationship Id=\"rId").append(sheetCount + 1)
          .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>\n");
        sb.append("</Relationships>");
        return sb.toString();
    }

    private static String buildStylesXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">\n"
                + "  <numFmts count=\"2\">\n"
                + "    <numFmt numFmtId=\"164\" formatCode=\"&quot;Rp &quot;#,##0\"/>\n"
                + "    <numFmt numFmtId=\"165\" formatCode=\"0.00&quot;%&quot;\"/>\n"
                + "  </numFmts>\n"
                + "  <fonts count=\"5\">\n"
                + "    <font><sz val=\"11\"/><name val=\"Calibri\"/></font>\n"
                + "    <font><b/><sz val=\"14\"/><color rgb=\"FF991B1B\"/><name val=\"Calibri\"/></font>\n"
                + "    <font><i/><sz val=\"10\"/><color rgb=\"FF475569\"/><name val=\"Calibri\"/></font>\n"
                + "    <font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font>\n"
                + "    <font><b/><sz val=\"11\"/><color rgb=\"FF0F172A\"/><name val=\"Calibri\"/></font>\n"
                + "  </fonts>\n"
                + "  <fills count=\"4\">\n"
                + "    <fill><patternFill patternType=\"none\"/></fill>\n"
                + "    <fill><patternFill patternType=\"gray125\"/></fill>\n"
                + "    <fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF1E293B\"/></patternFill></fill>\n"
                + "    <fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFFEF3C7\"/></patternFill></fill>\n"
                + "  </fills>\n"
                + "  <borders count=\"2\">\n"
                + "    <border><left/><right/><top/><bottom/><diagonal/></border>\n"
                + "    <border>\n"
                + "      <left style=\"thin\"><color rgb=\"FFCBD5E1\"/></left>\n"
                + "      <right style=\"thin\"><color rgb=\"FFCBD5E1\"/></right>\n"
                + "      <top style=\"thin\"><color rgb=\"FFCBD5E1\"/></top>\n"
                + "      <bottom style=\"thin\"><color rgb=\"FFCBD5E1\"/></bottom>\n"
                + "    </border>\n"
                + "  </borders>\n"
                + "  <cellStyleXfs count=\"1\">\n"
                + "    <xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/>\n"
                + "  </cellStyleXfs>\n"
                + "  <cellXfs count=\"8\">\n"
                + "    <xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>\n" // 0: default
                + "    <xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>\n" // 1: title
                + "    <xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>\n" // 2: subtitle
                + "    <xf numFmtId=\"0\" fontId=\"3\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>\n" // 3: table header
                + "    <xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\"/>\n" // 4: body cell
                + "    <xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\"/>\n" // 5: currency
                + "    <xf numFmtId=\"164\" fontId=\"4\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>\n" // 6: total bold
                + "    <xf numFmtId=\"165\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\"/>\n" // 7: percentage
                + "  </cellXfs>\n"
                + "</styleSheet>";
    }

    private static String buildWorksheetXml(SheetData sheet) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">\n");
        if (sheet.colWidths != null && sheet.colWidths.length > 0) {
            sb.append("  <cols>\n");
            for (int i = 0; i < sheet.colWidths.length; i++) {
                sb.append("    <col min=\"").append(i + 1).append("\" max=\"").append(i + 1)
                  .append("\" width=\"").append(sheet.colWidths[i]).append("\" customWidth=\"1\"/>\n");
            }
            sb.append("  </cols>\n");
        }
        sb.append("  <sheetData>\n");
        for (int rIdx = 0; rIdx < sheet.rows.size(); rIdx++) {
            RowData row = sheet.rows.get(rIdx);
            int rowNum = rIdx + 1;
            sb.append("    <row r=\"").append(rowNum).append("\">\n");
            for (int cIdx = 0; cIdx < row.cells.size(); cIdx++) {
                CellData cell = row.cells.get(cIdx);
                String ref = colLetter(cIdx) + rowNum;
                if (cell.isNumeric) {
                    sb.append("      <c r=\"").append(ref).append("\" s=\"").append(cell.styleIndex)
                      .append("\"><v>").append(cell.numericValue).append("</v></c>\n");
                } else {
                    sb.append("      <c r=\"").append(ref).append("\" t=\"inlineStr\" s=\"")
                      .append(cell.styleIndex).append("\"><is><t>")
                      .append(escapeXml(cell.stringValue)).append("</t></is></c>\n");
                }
            }
            sb.append("    </row>\n");
        }
        sb.append("  </sheetData>\n</worksheet>");
        return sb.toString();
    }

    private static String colLetter(int index) {
        StringBuilder sb = new StringBuilder();
        int n = index;
        while (n >= 0) {
            sb.insert(0, (char) ('A' + (n % 26)));
            n = (n / 26) - 1;
        }
        return sb.toString();
    }

    private static String escapeXml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private static class SheetData {
        final String name;
        final double[] colWidths;
        final List<RowData> rows = new ArrayList<>();

        SheetData(String name, double[] colWidths) {
            this.name = name;
            this.colWidths = colWidths;
        }

        void addRow(RowData row) {
            rows.add(row);
        }
    }

    private static class RowData {
        final List<CellData> cells = new ArrayList<>();

        static RowData empty() {
            return new RowData();
        }

        static RowData of(CellData... items) {
            RowData r = new RowData();
            for (CellData c : items) {
                r.cells.add(c);
            }
            return r;
        }
    }

    private static class CellData {
        final boolean isNumeric;
        final String stringValue;
        final double numericValue;
        final int styleIndex;

        private CellData(boolean isNumeric, String stringValue, double numericValue, int styleIndex) {
            this.isNumeric = isNumeric;
            this.stringValue = stringValue;
            this.numericValue = numericValue;
            this.styleIndex = styleIndex;
        }

        static CellData str(String val, int styleIndex) {
            return new CellData(false, val == null ? "" : val, 0, styleIndex);
        }

        static CellData num(double val, int styleIndex) {
            return new CellData(true, "", val, styleIndex);
        }
    }
}
