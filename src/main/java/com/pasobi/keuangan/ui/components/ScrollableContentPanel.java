package com.pasobi.keuangan.ui.components;

import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 * Panel konten yang melebar penuh mengikuti lebar viewport tapi tetap memakai
 * tinggi alaminya, sehingga seluruh halaman (bukan hanya tabel di dalamnya)
 * bisa digulir ke bawah saat kontennya lebih tinggi dari jendela — sama seperti
 * pola yang dipakai di halaman Ringkasan.
 */
public class ScrollableContentPanel extends JPanel implements Scrollable {

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL
                ? Math.max(24, visibleRect.height - 24)
                : Math.max(24, visibleRect.width - 24);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
