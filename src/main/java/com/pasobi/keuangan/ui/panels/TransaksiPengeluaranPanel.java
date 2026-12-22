package com.pasobi.keuangan.ui.panels;

import com.pasobi.keuangan.service.KeuanganService;
import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Menggabungkan pencatatan pembelian bahan baku, biaya produksi,
 * dan pengeluaran operasional dalam satu halaman dengan pilihan dropdown.
 * Panel transaksi lama tetap digunakan agar proses dan penyimpanan data tidak berubah.
 */
public class TransaksiPengeluaranPanel extends JPanel {

    private static final String BAHAN_BAKU = "BAHAN_BAKU";
    private static final String BIAYA_PRODUKSI = "BIAYA_PRODUKSI";
    private static final String OPERASIONAL = "OPERASIONAL";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JComboBox<String> cbJenisTransaksi = ThemeColors.createComboBox(new String[]{
        "Pembelian Bahan Baku", "Biaya Produksi", "Pengeluaran Operasional"
    });

    private final BahanBakuPanel bahanBakuPanel;
    private final BiayaProduksiPanel biayaProduksiPanel;
    private final PengeluaranPanel pengeluaranPanel;

    public TransaksiPengeluaranPanel(KeuanganService service, Runnable onDataChanged) {
        setLayout(new BorderLayout(0, 10));
        setBackground(ThemeColors.BG_MAIN);

        bahanBakuPanel = new BahanBakuPanel(service, onDataChanged);
        biayaProduksiPanel = new BiayaProduksiPanel(service, onDataChanged);
        pengeluaranPanel = new PengeluaranPanel(service, onDataChanged);

        cards.setOpaque(false);
        cards.add(bahanBakuPanel, BAHAN_BAKU);
        cards.add(biayaProduksiPanel, BIAYA_PRODUKSI);
        cards.add(pengeluaranPanel, OPERASIONAL);

        JPanel selectorCard = ThemeColors.createCardPanel();
        selectorCard.setLayout(new BorderLayout(12, 0));
        selectorCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(ThemeColors.BORDER_LIGHT),
                javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JPanel description = new JPanel();
        description.setOpaque(false);
        description.setLayout(new javax.swing.BoxLayout(description, javax.swing.BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Pilih Jenis Transaksi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(ThemeColors.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Pilih kategori pencatatan yang ingin dikelola.");
        subtitle.setFont(ThemeColors.FONT_CAPTION);
        subtitle.setForeground(ThemeColors.TEXT_SECONDARY);
        description.add(title);
        description.add(subtitle);

        cbJenisTransaksi.setPreferredSize(new Dimension(260, 36));
        cbJenisTransaksi.setMaximumRowCount(3);
        JPanel selectorRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        selectorRight.setOpaque(false);
        selectorRight.add(cbJenisTransaksi);

        selectorCard.add(description, BorderLayout.WEST);
        selectorCard.add(selectorRight, BorderLayout.EAST);

        add(selectorCard, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);

        cbJenisTransaksi.addActionListener(e -> showSelectedPanel());
        showSelectedPanel();
    }

    private void showSelectedPanel() {
        switch (cbJenisTransaksi.getSelectedIndex()) {
            case 0 -> cardLayout.show(cards, BAHAN_BAKU);
            case 1 -> cardLayout.show(cards, BIAYA_PRODUKSI);
            default -> cardLayout.show(cards, OPERASIONAL);
        }
        revalidate();
        repaint();
    }

    public void setCanDelete(boolean canDelete) {
        bahanBakuPanel.setCanDelete(canDelete);
        biayaProduksiPanel.setCanDelete(canDelete);
        pengeluaranPanel.setCanDelete(canDelete);
    }
}
