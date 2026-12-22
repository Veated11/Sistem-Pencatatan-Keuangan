package com.pasobi.keuangan.ui.components;

import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.Icon;

/**
 * Logo resmi PASOBI Ondel-Ondel Betawi yang dimuat dari resource gambar
 * dengan fallback vektor bersih bila resource tidak ditemukan.
 */
public class OndelIcon implements Icon {

    private static volatile BufferedImage cachedLogo;
    private final int size;

    public OndelIcon(int size) {
        this.size = size;
    }

    public static Image getLogoImage() {
        if (cachedLogo == null) {
            synchronized (OndelIcon.class) {
                if (cachedLogo == null) {
                    try {
                        URL url = OndelIcon.class.getResource("/images/pasobi-logo.png");
                        if (url != null) {
                            cachedLogo = ImageIO.read(url);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return cachedLogo;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        Image img = getLogoImage();
        if (img != null) {
            g2.drawImage(img, x, y, size, size, null);
        } else {
            // Fallback bila file gambar tidak tersedia
            g2.translate(x, y);
            g2.setColor(new Color(237, 235, 229));
            g2.fillOval(1, 1, size - 2, size - 2);
            g2.setColor(ThemeColors.BORDER_LIGHT);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(1, 1, size - 2, size - 2);

            g2.setColor(ThemeColors.BRAND_PRIMARY);
            g2.setFont(new Font("Serif", Font.BOLD, Math.max(12, size / 2)));
            FontMetrics fm = g2.getFontMetrics();
            String ch = "S";
            g2.drawString(ch, (size - fm.stringWidth(ch)) / 2, (size + fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
